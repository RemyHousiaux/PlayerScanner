import { useEffect, useState, type ReactNode } from "react";
import type { ClubSummary, Team } from "../types";
import "./Pages.css";

type ClubPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    club: ClubSummary;
    onBack: () => void;
    onTeamSelected: (team: Team) => void;
};

function ClubPage({ accountMenu, club, onBack, onTeamSelected }: ClubPageProps) {
    // null = les équipes ne sont pas encore arrivées ; [] = le club n'a aucune équipe
    const [teams, setTeams] = useState<Team[] | null>(null);
    const [error, setError] = useState("");

    // Se lance à l'ouverture de la page, puis à chaque changement de club.id
    useEffect(() => {
        fetch(`/api/clubs/${club.id}/teams`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: Team[]) => setTeams(data))
            .catch(() => setError("Les équipes n'ont pas pu être chargées. Réessaie dans un instant."));
    }, [club.id]);

    return (
        <div className="page">
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <div className="header-actions">
                    <button type="button" className="button-quiet" onClick={onBack}>
                        Retour à l'accueil
                    </button>
                    {accountMenu}
                </div>
            </header>

            <main className="club">
                <h1 className="page-title">{club.name}</h1>
                <h2 className="club-subtitle">Équipes</h2>

                {error && <p className="message-error" role="alert">{error}</p>}
                {!error && teams === null && <p>Chargement…</p>}
                {teams?.length === 0 && <p>Ce club n'a pas encore d'équipe.</p>}
                {teams !== null && teams.length > 0 && (
                    <ul className="team-list">
                        {teams.map((team) => (
                            <li key={team.id}>
                                <button type={"button"} className={"button-quiet"} onClick={() => onTeamSelected(team)}>
                                {team.name}
                                </button>
                            </li>

                        ))}
                    </ul>
                )}
            </main>
        </div>
    );
}

export default ClubPage;
