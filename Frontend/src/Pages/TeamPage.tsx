import type {Team, TeamMatch} from "../types";
import "./Pages.css";
import {useEffect, useState} from "react";

type TeamPageProps = {
    team: Team;
    onBack: () => void;
    onMatchSelected: (matchId: number) => void;
};

function TeamPage({ team, onBack, onMatchSelected }: TeamPageProps) {
    const [matches, setMatches] = useState<TeamMatch[] | null>(null);
    const [error, setError] = useState("");
    useEffect(() => {
        fetch(`http://localhost:8080/api/clubs/team/${team.id}/matches`)
            .then((response) => {
                if (!response.ok){
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: TeamMatch[]) => setMatches(data)).catch(() => setError("Les matchs n'ont pas pu etre chargés."));
    },[team.id])

    return (
        <div className="page">
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <button type="button" className="button-quiet" onClick={onBack}>Retour au club</button>
            </header>
            <main className="club">
                <h1 className="page-title">{team.name}</h1>
                <h2 className="club-subtitle">Matchs</h2>
                {error && <p className="message-error" role="alert">{error}</p>}
                {!error && matches === null && <p>Chargement…</p>}
                {matches?.length === 0 && <p>Cette équipe n'a pas encore de match.</p>}
                {matches !== null && matches.length > 0 && (
                    <ul className="team-list">
                        {matches.map((match) => (
                            <li key={match.id}>
                                <button type={"button"} className={"button-quiet"} onClick={() => onMatchSelected(match.id)}>
                                    {match.homeTeamName} – {match.awayTeamName}
                                </button>

                            </li>
                        ))}
                    </ul>
                )}
            </main>
        </div>
    );
}

export default TeamPage;
