import { useEffect, useState } from "react";
import type { PlayerInMatch, TeamPlayer } from "./types";
import { formatRating } from "./formatRating";

type TeamSheetProps = {
    teamId: number;
    players: PlayerInMatch[]; // les joueurs de cette équipe qui sont dans le match
    canEdit: boolean;
    onPlayerClick: (playerId: number) => void;
};


// Sous le terrain : tous les joueurs de l'équipe qui ne sont pas sur le terrain
function TeamSheet({ teamId, players, canEdit, onPlayerClick }: TeamSheetProps) {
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

    // Sortis : ils sont dans le match, mais ils n'ont plus de rond
    const wentOff = players.filter((player) => player.slot === null);
    // Sur le banc : ils sont dans l'équipe, mais pas dans le match
    const bench = teamPlayers.filter((teamPlayer) => !players.some((player) => player.playerId === teamPlayer.id));

    return (
        <section className="team-sheet">
            <h2>Remplaçants</h2>
            {error && <p className="message-error" role="alert">{error}</p>}
            <ul>
                {wentOff.map((player) => (
                    <li key={player.playerId}>
                        <button type="button" disabled={!canEdit} onClick={() => onPlayerClick(player.playerId)}>
                            {player.firstName} {player.lastName}
                            <span className="came-off" role="img" aria-label="Sorti du terrain">⇄</span>
                            <span className="team-sheet-info">{formatRating(player.rating)}</span>
                        </button>
                    </li>

                ))}
                {bench.map((player) => (
                    <li key={player.id}>
                        {player.firstName} {player.lastName}
                        <span className="team-sheet-info">{player.position}</span>
                    </li>
                ))}
            </ul>
            {!error && wentOff.length === 0 && bench.length === 0 && <p>Aucun remplaçant.</p>}
        </section>
    );
}

export default TeamSheet;
