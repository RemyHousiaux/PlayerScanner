export type MatchPlayerRole = "TITULAIRE" | "REMPLACANT";

export type MatchStatus =
    | "PROGRAMME"
    | "EN_COURS"
    | "MI_TEMPS"
    | "FINI"
    | "ANNULE";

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