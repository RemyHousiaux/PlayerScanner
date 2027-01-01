// Chaque interface doit avoir les mêmes noms de champs que son DTO Java (dossier Backend/.../org/example/dto),
// sinon le champ vaut undefined dans la page.

export type MatchPlayerRole = "TITULAIRE" | "REMPLACANT";

export type MatchStatus =
    | "PROGRAMME"
    | "EN_COURS"
    | "MI_TEMPS"
    | "FINI"
    | "ANNULE";

// Dernier mot de l'adresse : POST /api/matches/{id}/start, /end ou /resume ou /pause
export type StatusChange = "start" | "end" | "resume" | "pause";


// DTO Java : dto/Auth/CurrentUser
export interface CurrentUser {
    username: string; // nom affiché, plusieurs personnes peuvent avoir le même
    coachedTeamIds: number[]; // les équipes que l'utilisateur a le droit de modifier
}

// DTO Java : dto/Auth/RegisterRequest
export interface RegisterRequest {
    username: string;
    email: string;
    password: string;
}

// DTO Java : dto/Match/CreateMatchRequest
// L'adversaire est donné d'une seule des deux façons : opponentTeamId OU opponentName.
export interface CreateMatchRequest {
    teamId: number;          // l'équipe du coach
    atHome: boolean;         // vrai si elle joue à domicile
    opponentTeamId?: number; // une équipe de PlayerScanner…
    opponentName?: string;   // …ou le nom d'un adversaire hors PlayerScanner
    matchDate: string;       // ex. "2026-12-22T16:30"
}

// DTO Java : dto/Club/ClubSummary
export interface ClubSummary {
    id: number;
    name: string;
}


// DTO Java : dto/Team/TeamName
export interface Team {
    id: number;
    name: string;
}

// DTO Java : dto/Team/TeamMatch
export interface TeamMatch {
    id: number;
    homeTeamName: string;
    awayTeamName: string;
    matchDate: string;
    status: MatchStatus;
}

// DTO Java : dto/Match/PlayerInMatch
export interface PlayerInMatch {
    playerId: number;
    teamId: number;
    firstName: string;
    lastName: string;
    role: MatchPlayerRole;
    slot: number | null; // rond occupé sur le terrain (1 à 11), null si pas placé
    rating: number | null; // null si le service de notes ne répond pas
    actions: PlayerAction[];
}

// DTO Java : dto/Team/TeamPlayer
export interface TeamPlayer {
    id: number;
    firstName: string;
    lastName: string;
    position: string | null;
}

// DTO Java : dto/Team/CreatePlayerRequest
export interface CreatePlayerRequest {
    firstName: string;
    lastName: string;
    position: string | null; // nom de l'enum PositionOnField, ex. "MILIEU"
}

// DTO Java : dto/Match/MatchTeam
export interface MatchTeam {
    id: number;
    name: string;
    ghost: boolean; // adversaire hors PlayerScanner : sa composition reste vide
}

// DTO Java : dto/Match/MatchResponse
export interface Match {
    id: number;
    homeTeam: MatchTeam;
    awayTeam: MatchTeam;
    players: PlayerInMatch[];
    matchDate: string;
    status: MatchStatus;
    homeScore: number;
    awayScore: number;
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


// DTO Java : dto/Match/PlayerAction
export interface PlayerAction {
    id: number;
    label: string; // ex. "But"
}
