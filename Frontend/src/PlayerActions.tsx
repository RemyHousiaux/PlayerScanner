import {ActionType, PlayerInMatch} from "./types";
import {useEffect, useRef} from "react";
import { formatRating } from "./formatRating";


const actionChoices: { type: ActionType; label: string}[] = [
    { type: "BUT", label: "But" },
    { type: "PASSE_DECISIVE", label: "Passe décisive" },
    { type: "ARRET", label: "Arrêt" },
    { type: "BONNE_RELANCE", label: "Bonne relance" },
    { type: "MAUVAISE_RELANCE", label: "Mauvaise relance" },
    { type: "GOAL_CONCEDE", label: "Goal concédé" },
    { type: "CARTON_JAUNE", label: "Carton jaune" },
    { type: "ERREUR_DECISIVE", label: "Erreur décisive" },
    { type: "CARTON_ROUGE", label: "Carton rouge" },
];

type PlayerActionsProps = {
    player: PlayerInMatch;
    error: string;
    sending: boolean;
    onAdd: (actionType: ActionType) => void;
    onDelete: (actionId: number) => void;
    onReplace: () => void;
    onClose: () => void;
};

// Fenêtre qui s'ouvre au clic sur un joueur placé, pour noter ses actions
function PlayerActions({player, error, sending, onAdd, onDelete, onReplace, onClose}: PlayerActionsProps){
    const dialogRef = useRef<HTMLDialogElement>(null);
    useEffect(() => {
        dialogRef.current?.showModal();
    },[]);

    // « Goal concédé » est réservé au gardien, toujours dans le rond 1. Le backend le vérifie aussi.
    const availableChoices = actionChoices.filter((choice) =>
        choice.type !== "GOAL_CONCEDE" || player.slot === 1);

    return (
        <dialog ref={dialogRef} className="picker" aria-labelledby="actions-title" onClose={onClose}>
            <h2 id="actions-title">
                {player.firstName} {player.lastName} : {formatRating(player.rating)}
            </h2>
            {error && <p className="message-error" role="alert">{error}</p>}
            <div className="action-choices">
                {availableChoices.map((choice) => (
                    <button key={choice.type} type="button" className="button-quiet" onClick={() => onAdd(choice.type)} disabled={sending} >
                        {choice.label}
                    </button>
                ))}
            </div>
            <ul className={"action-list"}>{player.actions.map((action) => (
                <li key={action.id}>{action.label}
                    <button type={"button"} className={"button-quiet"} onClick={() => onDelete((action.id))} disabled={sending}>
                        Supprimer
                    </button>
                </li>
            ))}
            </ul>
            <div className="picker-actions">
                {player.slot !== null && (
                    <button type="button" className="button-quiet" onClick={onReplace}>Remplacer</button>
                )}
                <button type="button" className="button-quiet" onClick={onClose}>Fermer</button>
            </div>
        </dialog>
    );
}
export default PlayerActions;
