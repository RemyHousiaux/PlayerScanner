import { useEffect, useRef, useState } from "react";
import type { PlayerInMatch, TeamPlayer } from "./types";

type PlayerPickerProps = {
    teamId: number;
    placedPlayers: PlayerInMatch[];
    currentPlayer: PlayerInMatch | undefined;
    onPick: (playerId: number) => void;
    onRemove: () => void;
    onClose: () => void;
};

// Fenêtre qui s'ouvre au clic sur un rond, pour choisir le joueur
function PlayerPicker({ teamId, placedPlayers, currentPlayer, onPick, onRemove, onClose }: PlayerPickerProps) {
    const dialogRef = useRef<HTMLDialogElement>(null);
    const [teamPlayers, setTeamPlayers] = useState<TeamPlayer[] | null>(null);
    const [error, setError] = useState("");

    // <dialog> est une balise du navigateur : showModal() l'ouvre par-dessus la page
    useEffect(() => {
        dialogRef.current?.showModal();
    }, []);

    useEffect(() => {
        fetch(`http://localhost:8080/api/clubs/team/${teamId}/players`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: TeamPlayer[]) => setTeamPlayers(data))
            .catch(() => setError("Les joueurs n'ont pas pu être chargés."));
    }, [teamId]);

    // On ne propose que les joueurs qui ne sont pas déjà sur le terrain
    const availablePlayers = teamPlayers?.filter(
        (player) => !placedPlayers.some((placed) => placed.playerId === player.id),
    );

    return (
        <dialog ref={dialogRef} className="picker" aria-labelledby="picker-title" onClose={onClose}>
            <h2 id="picker-title">
                {currentPlayer ? `Remplacer ${currentPlayer.firstName} ${currentPlayer.lastName}` : "Choisir un joueur"}
            </h2>

            {error && <p className="message-error" role="alert">{error}</p>}
            {!error && !availablePlayers && <p>Chargement…</p>}
            {availablePlayers?.length === 0 && <p>Aucun autre joueur disponible dans cette équipe.</p>}

            <ul className="picker-list">
                {availablePlayers?.map((player) => (
                    <li key={player.id}>
                        <button type="button" onClick={() => onPick(player.id)}>
                            {player.firstName} {player.lastName}
                            <span>{player.position}</span>
                        </button>
                    </li>
                ))}
            </ul>

            <div className="picker-actions">
                {currentPlayer && (
                    <button type="button" className="button-quiet" onClick={onRemove}>Retirer du terrain</button>
                )}
                <button type="button" className="button-quiet" onClick={onClose}>Annuler</button>
            </div>
        </dialog>
    );
}

export default PlayerPicker;
