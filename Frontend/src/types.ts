export type MatchPlayerRole = "TITULAIRE" | "REMPLACANT";

export type MatchStatus =
    | "PROGRAMME"
    | "EN_COURS"
    | "MI_TEMPS"
    | "FINI"
    | "ANNULE";

// Dernier mot de l'adresse : POST /api/matches/{id}/start, /end ou /resume ou /pause
export type StatusChange = "start" | "end" | "resume" | "pause";


// Même forme que le record Java CurrentUser
export interface CurrentUser {
    username: string; // nom affiché, plusieurs personnes peuvent avoir le même
    coachedTeamIds: number[]; // les équipes que l'utilisateur a le droit de modifier
}

// Doit avoir les mêmes noms de champs que le record Java RegisterRequest
export interface RegisterRequest {
    username: string;
    email: string;
    password: string;
}

// Doit avoir les mêmes noms de champs que le record Java CreateMatchRequest.
// L'adversaire est donné d'une seule des deux façons : opponentTeamId OU opponentName.
export interface CreateMatchRequest {
    teamId: number;          // l'équipe du coach
    atHome: boolean;         // vrai si elle joue à domicile
    opponentTeamId?: number; // une équipe de PlayerScanner…
    opponentName?: string;   // …ou le nom d'un adversaire hors PlayerScanner
    matchDate: string;       // ex. "2026-12-22T16:30"
}

export interface ClubSummary {
    id: number;
    name: string;
}


export interface Team {
    id: number;
    name: string;
}

export interface TeamMatch {
    id: number;
    homeTeamName: string;
    awayTeamName: string;
    matchDate: string;
    status: MatchStatus;
}

export interface PlayerInMatch {
    playerId: number;
    teamId: number;
    firstName: string;
    lastName: string;
    role: MatchPlayerRole;
    slot: number | null; // rond occupé sur le terrain (1 à 11), null si pas placé
    rating: number;
    actions: PlayerAction[];
}

export interface TeamPlayer {
    id: number;
    firstName: string;
    lastName: string;
    position: string | null;
}

// Doit avoir les mêmes noms de champs que le record Java CreatePlayerRequest
export interface CreatePlayerRequest {
    firstName: string;
    lastName: string;
    position: string | null; // nom de l'enum PositionOnField, ex. "MILIEU"
}

// Même forme que le record Java MatchTeam
export interface MatchTeam {
    id: number;
    name: string;
    ghost: boolean; // adversaire hors PlayerScanner : sa composition reste vide
}

export interface Match {
    id: number;
    homeTeam: MatchTeam;
    awayTeam: MatchTeam;
    players: PlayerInMatch[];
    matchDate: string;
    status: MatchStatus;
}

export type ActionType =
    | "BUT"
    | "PASSE_DECISIVE"
    | "ARRET"
    | "BONNE_RELANCE"
    | "MAUVAISE_RELANCE"
    | "GOAL_CONCEDE"
    | "CARTON_JAUNE"
    | "ERREUR_DECISIVE"
    | "CARTON_ROUGE";


// Même forme que le record Java PlayerAction
export interface PlayerAction {
    id: number;
    label: string; // ex. "But"
}
