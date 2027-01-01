import type { PlayerInMatch } from "./types";
import { formatRating } from "./formatRating";

// Le 4-4-2 : un rond par poste. x et y sont des pourcentages du terrain (0,0 = en haut à gauche).
// Le numéro de slot est celui enregistré en base.
const formation = [
    { slot: 1, label: "Gardien", x: 50, y: 89 },
    { slot: 2, label: "Arrière gauche", x: 14, y: 66 },
    { slot: 3, label: "Défenseur central", x: 38, y: 70 },
    { slot: 4, label: "Défenseur central", x: 62, y: 70 },
    { slot: 5, label: "Arrière droit", x: 86, y: 66 },
    { slot: 6, label: "Milieu gauche", x: 14, y: 39 },
    { slot: 7, label: "Milieu central", x: 38, y: 43 },
    { slot: 8, label: "Milieu central", x: 62, y: 43 },
    { slot: 9, label: "Milieu droit", x: 86, y: 39 },
    { slot: 10, label: "Attaquant", x: 35, y: 16 },
    { slot: 11, label: "Attaquant", x: 65, y: 16 },
];

type PitchProps = {
    players: PlayerInMatch[];
    canEdit: boolean;
    onSlotClick: (slot: number) => void;
};

function Pitch({ players, canEdit, onSlotClick }: PitchProps) {
    return (
        <div className="pitch">
            <svg className="pitch-lines" viewBox="0 0 400 560" aria-hidden="true">
                <rect x="10" y="10" width="380" height="540" />
                <path d="M10 280H390" />
                <circle cx="200" cy="280" r="50" />
                <path d="M100 10v80h200v-80M150 10v30h100v-30" />
                <path d="M100 550v-80h200v80M150 550v-30h100v30" />
            </svg>

            {formation.map((position) => {
                // Cherche le joueur placé dans ce rond (undefined si le rond est vide)
                const player = players.find((candidate) => candidate.slot === position.slot);

                return (
                    <button
                        key={position.slot}
                        type="button"
                        className={player ? "slot slot--filled" : "slot"}
                        style={{ left: `${position.x}%`, top: `${position.y}%` }}
                        disabled={!canEdit}
                        aria-label={`${position.label} : ${player ? `${player.firstName} ${player.lastName}, note ${formatRating(player.rating)}` : "libre"}`}
                        onClick={() => onSlotClick(position.slot)}
                    >
                        <span className="slot-circle">
                            {player ? player.firstName[0] + player.lastName[0] : canEdit && "+"}
                        </span>
                        <span className="slot-name">{player ? player.lastName : position.label}</span>
                        {player && <span className="slot-rating">{formatRating(player.rating)}</span>}
                    </button>
                );
            })}
        </div>
    );
}

export default Pitch;
