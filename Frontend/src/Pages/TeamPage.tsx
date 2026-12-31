import { deleteTeam, fetchWithCsrf, writeErrorMessage } from "../api";
import type {CreatePlayerRequest, Team, TeamMatch, TeamPlayer} from "../types";
import { findFormError } from "../formValidation";
import PageHeader from "../PageHeader";
import "./Pages.css";
import {useEffect, useState, type ReactNode, type SubmitEvent} from "react";

// Les positions possibles : value = nom de l'enum Java PositionOnField, label = texte affiché
const positions = [
    { value: "GARDIEN", label: "Gardien" },
    { value: "DEFENSEUR_GAUCHE", label: "Défenseur gauche" },
    { value: "DEFENSEUR_CENTRALE", label: "Défenseur central" },
    { value: "DEFENSEUR_DROIT", label: "Défenseur droit" },
    { value: "MILIEU_DEFENSIF", label: "Milieu défensif" },
    { value: "MILIEU_GAUCHE", label: "Milieu gauche" },
    { value: "MILIEU", label: "Milieu" },
    { value: "MILIEU_DROIT", label: "Milieu droit" },
    { value: "MILIEU_OFFENSIF", label: "Milieu offensif" },
    { value: "AILIER", label: "Ailier" },
    { value: "ATTAQUANT", label: "Attaquant" },
];

type TeamPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    team: Team;
    canEdit: boolean; // true si l'utilisateur connecté est le coach de cette équipe
    onBack: () => void;
    onMatchSelected: (matchId: number) => void;
    onCreateMatch: () => void;
    onDeleted: () => void;
};

function TeamPage({ accountMenu, team, canEdit, onBack, onMatchSelected, onCreateMatch, onDeleted }: TeamPageProps) {
    const [matches, setMatches] = useState<TeamMatch[] | null>(null);
    const [error, setError] = useState("");
    const [players, setPlayers] = useState<TeamPlayer[] | null>(null);
    const [playerError, setPlayerError] = useState("");
    const [firstName, setFirstName] = useState("");
    const [lastName, setLastName] = useState("");
    const [position, setPosition] = useState("");   // "" = pas de position choisie
    const [saving, setSaving] = useState(false);
    const [formError, setFormError] = useState("");
    const [deleting, setDeleting] = useState(false);
    const [deleteError, setDeleteError] = useState("");

    // Va chercher les matchs de l'équipe
    useEffect(() => {
        fetch(`/api/clubs/team/${team.id}/matches`)
            .then((response) => {
                if (!response.ok){
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: TeamMatch[]) => setMatches(data)).catch(() => setError("Les matchs n'ont pas pu etre chargés."));
    },[team.id])


    // Va chercher les joueurs de l'équipe

    useEffect(() => {
        fetch(`/api/clubs/team/${team.id}/players`)
            .then((response) => {
                if (!response.ok){
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: TeamPlayer[]) => setPlayers(data)).catch(() => setPlayerError("Les Joueurs n'ont pas pu être chargés"));
    },[team.id])

    async function handleSubmit(event: SubmitEvent<HTMLFormElement>){
        event.preventDefault(); // empêche le navigateur de recharger la page
        const formError = findFormError(event.currentTarget);
        if (formError !== null) {
            setFormError(formError);
            return;
        }
        setFormError("");
        setSaving(true);

        const newPlayer: CreatePlayerRequest = {
            firstName: firstName.trim(),
            lastName: lastName.trim(),
            position: position === "" ? null : position, // "" (rien choisi) devient null pour Java
        };

        try{
            const response = await fetchWithCsrf(`/api/clubs/team/${team.id}/players`, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(newPlayer),
            });

            if (!response.ok){
                setFormError(writeErrorMessage(response, "Le joueur n'a pas pu être ajouté."));
                return;
            }

            const createdPlayer = (await response.json()) as TeamPlayer;
            // Nouvelle liste = anciens joueurs + le joueur créé
            setPlayers([...(players ?? []), createdPlayer]);

            // Vide le formulaire pour enchaîner avec le joueur suivant
            setFirstName("");
            setLastName("");
            setPosition("");
        }catch {
            setFormError("Le serveur ne répond pas. Réessaie dans un instant.");
        }finally {
            setSaving(false);
        }
    }

    async function handleDelete() {
        const confirmed = window.confirm(
            `Supprimer ${team.name}, ses joueurs et leurs notes ? Si c'est la dernière équipe du club, le club sera supprimé aussi. Tu ne pourras pas revenir en arrière.`
        );
        if (!confirmed) {
            return;
        }
        setDeleteError("");
        setDeleting(true);
        try {
            const error = await deleteTeam(team.id);
            if (error !== null) {
                setDeleteError(error);
                return;
            }
            onDeleted();
        } catch {
            setDeleteError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setDeleting(false);
        }
    }

    return (
        <div className="page">
            <PageHeader backLabel="Retour au club" onBack={onBack} accountMenu={accountMenu} />
            <main className="team">
                <h1 className="page-title team-title">{team.name}</h1>

                <section>
                    <h2 className="club-subtitle">Matchs</h2>

                    {canEdit && (
                        <div className="team-actions">
                            <button type="button" className="button-quiet" onClick={onCreateMatch}>
                                Créer un match
                            </button>
                        </div>
                    )}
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
                </section>

                <section>
                    <h2 className="club-subtitle">Effectif</h2>
                    {playerError && <p className="message-error" role="alert">{playerError}</p>}
                    {!playerError && players === null && <p>Chargement…</p>}
                    {players?.length === 0 && <p>Aucun joueur dans cette équipe.</p>}
                    {players !== null && players.length > 0 && (
                        <ul className="team-list">
                            {players.map((player) => (
                                <li key={player.id} className="player-row">
                                    <span>{player.firstName} {player.lastName}</span>
                                    <span className="player-position">{player.position}</span>
                                </li>
                            ))}
                        </ul>
                    )}

                    {canEdit && (
                        <form className="player-form" noValidate onSubmit={handleSubmit}>
                            <h3>Ajouter un joueur</h3>
                            <label>
                                Prénom
                                <input required maxLength={50} value={firstName} onChange={(event) => setFirstName(event.target.value)} />
                            </label>
                            <label>
                                Nom
                                <input required maxLength={50} value={lastName} onChange={(event) => setLastName(event.target.value)} />
                            </label>
                            <label>
                                Position
                                <select value={position} onChange={(event) => setPosition(event.target.value)}>
                                    <option value="">Non précisée</option>
                                    {positions.map((option) => (
                                        <option key={option.value} value={option.value}>{option.label}</option>
                                    ))}
                                </select>
                            </label>
                            <button type="submit" disabled={saving}>
                                {saving ? "Ajout…" : "Ajouter"}
                            </button>
                            {formError && <p className="message-error" role="alert">{formError}</p>}
                        </form>
                    )}
                </section>

                {canEdit && (
                    <div className="team-delete">
                        <button type="button" className="button-danger" disabled={deleting} onClick={handleDelete}>
                            {deleting ? "Suppression…" : "Supprimer l'équipe"}
                        </button>
                        {deleteError && <p className="message-error" role="alert">{deleteError}</p>}
                    </div>
                )}
            </main>
        </div>
    );
}

export default TeamPage;
