export type MatchPlayerRole = "TITULAIRE" | "REMPLACANT";

export type MatchStatus =
    | "PROGRAMME"
    | "EN_COURS"
    | "MI_TEMPS"
    | "FINI"
    | "ANNULE";

export interface Team {
    id: number;
    name: string;
}

export interface PlayerInMatch {
    playerId: number;
    teamId: number;
    firstName: string;
    lastName: string;
    role: MatchPlayerRole;
}

export interface Match {
    id: number;
    homeTeam: Team;
    awayTeam: Team;
    players: PlayerInMatch[];
    matchDate: string;
    status: MatchStatus;
}