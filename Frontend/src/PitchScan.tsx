// Dessin décoratif de l'accueil : un cadre « scanne » les joueurs et s'arrête sur le n°10.
// Les positions sont exprimées dans le repère du SVG (400 x 560).
const players = [
    { number: 1, x: 200, y: 500 },
    { number: 3, x: 62, y: 395 },
    { number: 4, x: 150, y: 415 },
    { number: 5, x: 250, y: 415 },
    { number: 2, x: 338, y: 395 },
    { number: 8, x: 110, y: 235 },
    { number: 6, x: 200, y: 330 },
    { number: 10, x: 290, y: 235 },
    { number: 11, x: 75, y: 130 },
    { number: 9, x: 200, y: 115 },
    { number: 7, x: 325, y: 130 },
];

function PitchScan() {
    return (
        <svg className="pitch-scan" viewBox="0 0 400 560" aria-hidden="true">
            <g className="pitch-scan__lines">
                <rect x="10" y="10" width="380" height="540" />
                <path d="M10 280H390" />
                <circle cx="200" cy="280" r="50" />
                <path d="M100 10v80h200v-80M150 10v30h100v-30" />
                <path d="M100 550v-80h200v80M150 550v-30h100v30" />
            </g>

            {players.map((player) => (
                <g key={player.number} className={player.number === 10 ? "pitch-scan__target" : "pitch-scan__player"}>
                    <circle cx={player.x} cy={player.y} r="16" />
                    <text x={player.x} y={player.y} dy="0.35em">{player.number}</text>
                </g>
            ))}

            <path
                className="pitch-scan__frame"
                d="M-28 -14v-14h14M14 -28h14v14M28 14v14h-14M-14 28h-14v-14"
            />
        </svg>
    );
}

export default PitchScan;
