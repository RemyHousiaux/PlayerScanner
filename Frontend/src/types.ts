export type MatchPlayerRole = "TITULAIRE" | "REMPLACANT";

export type MatchStatus =
    | "PROGRAMME"
    | "EN_COURS"
    | "MI_TEMPS"
    | "FINI"
    | "ANNULE";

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
}

export interface Match {
    id: number;
    homeTeam: Team;
    awayTeam: Team;
    players: PlayerInMatch[];
    matchDate: string;
    status: MatchStatus;
}