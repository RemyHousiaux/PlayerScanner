import { useEffect, useState } from "react";
import type { PlayerInMatch, TeamPlayer } from "./types";

type TeamSheetProps = {
    teamId: number;
    players: PlayerInMatch[]; // les joueurs de cette équipe qui sont dans le match
};

// La feuille de match, sous le terrain : les remplaçants et les titulaires sortis
function TeamSheet({ teamId, players }: TeamSheetProps) {
    const [teamPlayers, setTeamPlayers] = useState<TeamPlayer[]>([]);
    const [error, setError] = useState("");

    useEffect(() => {
        fetch(`/api/clubs/team/${teamId}/players`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: TeamPlayer[]) => setTeamPlayers(data))
            .catch(() => setError("Les remplaçants n'ont pas pu être chargés."));
    }, [teamId]);

    // Entrés en jeu : ils ont commencé remplaçants, mais ils sont dans le match
    const cameOn = players.filter((player) => player.role === "REMPLACANT");
    // Sortis : ils ont commencé titulaires, mais ils n'ont plus de rond
    const wentOff = players.filter((player) => player.role === "TITULAIRE" && player.slot === null);
    // Sur le banc : ils sont dans l'équipe, mais pas dans le match
    const bench = teamPlayers.filter((teamPlayer) => !players.some((player) => player.playerId === teamPlayer.id));

    return (
        <section className="team-sheet">
            <h2>Remplaçants</h2>
            {error && <p className="message-error" role="alert">{error}</p>}
            <ul>
                {cameOn.map((player) => (
                    <li key={player.playerId}>
                        {player.firstName} {player.lastName}
                        <span className="came-on" role="img" aria-label="Entré en jeu">⇄</span>
                        <span className="team-sheet-info">{player.rating.toLocaleString("fr-BE")}</span>
                    </li>
                ))}
                {bench.map((player) => (
                    <li key={player.id}>
                        {player.firstName} {player.lastName}
                        <span className="team-sheet-info">{player.position}</span>
                    </li>
                ))}
            </ul>

            {wentOff.length > 0 && (
                <>
                    <h2>Sortis</h2>
                    <ul>
                        {wentOff.map((player) => (
                            <li key={player.playerId}>
                                <li key={player.playerId}>
                                    {player.firstName} {player.lastName}
                                    <span className="team-sheet-info">{player.rating.toLocaleString("fr-BE")}</span>
                                </li>
                            </li>
                        ))}
                    </ul>
                </>
            )}
        </section>
    );
}

export default TeamSheet;
