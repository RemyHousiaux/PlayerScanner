import type { CurrentUser } from "./types";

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

// Renvoie l'utilisateur connecté, ou null si le nom ou le mot de passe est faux
export async function login(username: string, password: string): Promise<CurrentUser | null> {
    const response = await fetchWithCsrf("/api/auth/login", {
        method: "POST",
        // URLSearchParams = format d'un formulaire HTML classique, celui que formLogin() attend (pas du JSON)
        body: new URLSearchParams({ username, password }),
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

export async function logout(): Promise<void> {
    const response = await fetchWithCsrf("/api/auth/logout", { method: "POST" });
    if (!response.ok) {
        throw new Error(`Erreur ${response.status}`);
    }
}

// Le message à afficher quand une modification est refusée.
// 401 = le backend ne nous reconnaît plus (session expirée, ou serveur redémarré).
export function writeErrorMessage(response: Response, defaultMessage: string): string {
    return response.status === 401
        ? "Ta session a expiré. Déconnecte-toi, puis reconnecte-toi."
        : defaultMessage;
}
