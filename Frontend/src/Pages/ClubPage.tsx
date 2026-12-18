import { useEffect, useState, type ReactNode, type SubmitEvent } from "react";
import { fetchWithCsrf, readWriteError } from "../api";
import type { ClubSummary, Team } from "../types";
import { findFormError } from "../formValidation";
import "./Pages.css";

type ClubPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    isLoggedIn: boolean; // un coach connecté peut ajouter son équipe
    club: ClubSummary;
    onBack: () => void;
    onTeamSelected: (team: Team) => void;
    onTeamCreated: (team: Team) => void;
};

function ClubPage({ accountMenu, isLoggedIn, club, onBack, onTeamSelected, onTeamCreated }: ClubPageProps) {
    // null = les équipes ne sont pas encore arrivées ; [] = le club n'a aucune équipe
    const [teams, setTeams] = useState<Team[] | null>(null);
    const [error, setError] = useState("");
    const [teamName, setTeamName] = useState("");
    const [saving, setSaving] = useState(false);
    const [formError, setFormError] = useState("");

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

    async function handleCreateTeam(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        const formError = findFormError(event.currentTarget);
        if (formError !== null) {
            setFormError(formError);
            return;
        }
        setFormError("");
        setSaving(true);
        try {
            const response = await fetchWithCsrf(`/api/clubs/${club.id}/teams`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name: teamName.trim() }),
            });
            if (!response.ok) {
                setFormError(await readWriteError(response, "L'équipe n'a pas pu être créée. Réessaie."));
                return;
            }
            onTeamCreated((await response.json()) as Team);
        } catch {
            setFormError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSaving(false);
        }
    }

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

                {isLoggedIn && (
                    <form className="player-form" noValidate onSubmit={handleCreateTeam}>
                        <h3>Ajouter mon équipe</h3>
                        <p>Tu en deviendras le coach.</p>
                        <label>
                            Nom de l'équipe
                            <input
                                required
                                maxLength={100}
                                placeholder="Ex. : Équipe B, U17…"
                                value={teamName}
                                onChange={(event) => setTeamName(event.target.value)}
                            />
                        </label>
                        <button type="submit" disabled={saving}>
                            {saving ? "Création…" : "Créer l'équipe"}
                        </button>
                        {formError && <p className="message-error" role="alert">{formError}</p>}
                    </form>
                )}
            </main>
        </div>
    );
}

export default ClubPage;
