import type { CurrentUser, RegisterRequest } from "./types";

// Les appels au backend liés à la connexion, et les requêtes qui modifient des données.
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

// Renvoie l'utilisateur connecté, ou null si l'email ou le mot de passe est faux
export async function login(email: string, password: string): Promise<CurrentUser | null> {
    const response = await fetchWithCsrf("/api/auth/login", {
        method: "POST",
        // URLSearchParams = format d'un formulaire HTML classique, celui que formLogin() attend (pas du JSON)
        body: new URLSearchParams({ email, password }),
    });
    if (response.status === 401) return null;
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }

    const user = await fetchCurrentUser();
    if (user === null) {
        // Mot de passe accepté mais session non reconnue : ce n'est pas une erreur de saisie
        throw new Error("Session absente après la connexion");
    }
    return user;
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
export function writeErrorMessage(response: Response, defaultMessage: string): string {
    return response.status === 401
        ? "Ta session a expiré. Déconnecte-toi, puis reconnecte-toi."
        : defaultMessage;
}
