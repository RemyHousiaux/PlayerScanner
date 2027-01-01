import type {
    ActionType,
    ClubSummary,
    CreateMatchRequest,
    CurrentUser,
    Match,
    RegisterRequest,
    StatusChange,
    Team
} from "./types";

// Les appels au backend : connexion, recherche de clubs, création de match,
// et l'outil pour les requêtes qui modifient des données.
// Le cookie de session est envoyé automatiquement par le navigateur : rien à faire pour lui.

// Spring dépose un jeton CSRF dans le cookie XSRF-TOKEN. Seul notre site peut le lire.
function readCsrfToken(): string | null {
    const found = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
    return found ? decodeURIComponent(found[1]) : null;
}

// À utiliser à la place de fetch pour toute requête POST, PUT ou DELETE :
// recopie le jeton CSRF dans un en-tête, sinon Spring répond 403.
export async function fetchWithCsrf(url: string, options: RequestInit): Promise<Response> {
    if (readCsrfToken() === null) {
        await fetch("/api/auth/me"); // n'importe quelle lecture suffit pour recevoir le cookie
    }
    const headers = new Headers(options.headers);
    headers.set("X-XSRF-TOKEN", readCsrfToken() ?? "");
    return fetch(url, { ...options, headers });
}

// Renvoie l'utilisateur connecté, ou null si personne n'est connecté
export async function fetchCurrentUser(): Promise<CurrentUser | null> {
    const response = await fetch("/api/auth/me");
    if (response.status === 401) return null;
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return (await response.json()) as CurrentUser;
}

// Renvoie l'utilisateur connecté, ou le message à afficher si le backend refuse
export async function login(email: string, password: string): Promise<{ user: CurrentUser } | { error: string }> {
    const response = await fetchWithCsrf("/api/auth/login", {
        method: "POST",
        // URLSearchParams = format d'un formulaire HTML classique, celui que formLogin() attend (pas du JSON)
        body: new URLSearchParams({ email, password }),
    });
    if (response.status === 401) {
        return { error: "Email ou mot de passe incorrect." };
    }
    if (response.status === 429) {
        return { error: "Trop d'essais. Réessaie dans 15 minutes." };
    }
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }

    const user = await fetchCurrentUser();
    if (user === null) {
        // Mot de passe accepté mais session non reconnue : ce n'est pas une erreur de saisie
        throw new Error("Session absente après la connexion");
    }
    return { user };
}


// Crée un compte coach. Renvoie null si tout va bien, sinon la raison du refus à afficher.
export async function register(request: RegisterRequest): Promise<string | null> {
    const response = await fetchWithCsrf("/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(request),
    });
    if (response.status === 409) {
        // Email déjà pris : le message vient de ConflictException, côté Java
        const problem = (await response.json()) as { detail: string };
        return problem.detail;
    }
    if (response.status === 400) {
        return "Vérifie le nom, l'email et le mot de passe.";
    }
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return null;
}

export async function logout(): Promise<void> {
    const response = await fetchWithCsrf("/api/auth/logout", { method: "POST" });
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
}

// Cherche un club par son nom. Renvoie null s'il n'existe pas dans PlayerScanner.
export async function searchClub(name: string): Promise<ClubSummary | null> {
    // encodeURIComponent : un nom avec des espaces ou des accents reste une adresse valide
    const response = await fetch(`/api/clubs/search/${encodeURIComponent(name)}`);
    if (response.status === 404) return null;
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return (await response.json()) as ClubSummary;
}

// Les clubs dont le nom contient ce texte (10 au maximum). Liste vide si aucun ne correspond.
export async function searchClubs(text: string): Promise<ClubSummary[]> {
    const response = await fetch(`/api/clubs?name=${encodeURIComponent(text)}`);
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return (await response.json()) as ClubSummary[];
}


// Les équipes d'un club
export async function fetchClubTeams(clubId: number): Promise<Team[]> {
    const response = await fetch(`/api/clubs/${clubId}/teams`);
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return (await response.json()) as Team[];
}

// Crée un match. Renvoie l'id du match créé, ou le message à afficher si le backend refuse.
export async function createMatch(request: CreateMatchRequest): Promise<{ matchId: number } | { error: string }> {
    const response = await fetchWithCsrf("/api/matches", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(request),
    });
    if (!response.ok) {
        return { error: await readWriteError(response, "Le match n'a pas pu être créé. Vérifie les informations et réessaie.") };
    }
    const createdMatch = (await response.json()) as { id: number };
    return { matchId: createdMatch.id };
}

// Charge un match : équipes, joueurs, score et statut
export async function fetchMatch(matchId: number): Promise<Match> {
    const response = await fetch(`/api/matches/${matchId}`);
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
    return (await response.json()) as Match;
}

export async function addAction(
    matchId: number,
    playerId: number,
    actionType: ActionType,
): Promise<{ match: Match } | { error: string }> {
    const response = await fetchWithCsrf(`/api/matches/${matchId}/players/${playerId}/actions`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ actionType }),
    });
    if (!response.ok){
        return {error: await readWriteError(response,"L'action n'a pas pu être ajoutée. Réessaie.")}
    }
    return {match: (await response.json()) as Match};
}

export async function deleteAction(
    matchId: number,
    actionId: number,
): Promise<{match: Match} | {error: string}>{
    const response = await fetchWithCsrf(`/api/matches/${matchId}/actions/${actionId}`,{
        method: "DELETE",
    });
    if (!response.ok){
        return {error: await readWriteError(response,"L'action n'a pas pu être supprimée. Réessaie.")}
    }
    return {match: (await response.json()) as Match}
}


// Remplace l'adversaire fantôme par une vraie équipe. Renvoie le match à jour, ou le message à afficher si le backend refuse.
export async function linkOpponent(
    matchId: number,
    teamId: number,
): Promise<{ match: Match } | { error: string }> {
    const response = await fetchWithCsrf(`/api/matches/${matchId}/opponent`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ teamId }),
    });
    if (!response.ok) {
        return { error: await readWriteError(response, "L'adversaire n'a pas pu être changé. Réessaie.") };
    }
    return { match: (await response.json()) as Match };
}


// Supprime une équipe. Renvoie le message à afficher si le backend refuse, ou null si c'est fait.
export async function deleteTeam(teamId: number): Promise<string | null> {
    const response = await fetchWithCsrf(`/api/clubs/team/${teamId}`, {
        method: "DELETE",
    });
    if (!response.ok) {
        return await readWriteError(response, "L'équipe n'a pas pu être supprimée. Réessaie.");
    }
    return null;
}


const statusErrors: Record<StatusChange, string> = {
    start: "Le match n'a pas pu être démarré. Réessaie.",
    end: "Le match n'a pas pu être terminé. Réessaie.",
    resume: "Le match n'a pas pu être repris. Réessaie.",
    pause: "Le match n'a pas pu être mis en pause. Réessaie.",
};

// Démarre, termine ou reprend un match. Renvoie le match à jour, ou le message à afficher si le backend refuse.
export async function changeMatchStatus(
    matchId: number,
    change: StatusChange,
): Promise<{match: Match} | {error: string}>{
    const response = await fetchWithCsrf(`/api/matches/${matchId}/${change}`,{
        method: "POST",
    });
    if (!response.ok){
        return {error: await readWriteError(response, statusErrors[change])};
    }
    return {match: (await response.json()) as Match}
}


// Comme writeErrorMessage, mais pour un 409 (conflit) on affiche la raison donnée par le backend
export async function readWriteError(response: Response, defaultMessage: string): Promise<string> {
    if (response.status === 409) {
        const problem = (await response.json()) as { detail: string };
        return problem.detail;
    }
    return writeErrorMessage(response, defaultMessage);
}

// Le message à afficher quand une modification est refusée.
// 401 = le backend ne nous reconnaît plus (session expirée, ou serveur redémarré).
// 502, 503, 504 = le backend est éteint ou redémarre : c'est l'intermédiaire (Vite ou Vercel) qui répond à sa place.
export function writeErrorMessage(response: Response, defaultMessage: string): string {
    if (response.status === 401) {
        return "Ta session a expiré. Déconnecte-toi, puis reconnecte-toi.";
    }
    if ([502, 503, 504].includes(response.status)) {
        return "Le serveur ne répond pas. Réessaie dans un instant.";
    }
    return defaultMessage;
}
