import { useState, type KeyboardEvent, type ReactNode, type SubmitEvent } from "react";
import { fetchWithCsrf, writeErrorMessage } from "../api";
import type { ClubSummary, Team } from "../types";
import { findFormError } from "../formValidation";
import "./Pages.css";

type CreateMatchPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    team: Team;                             // l'équipe de la page : elle joue à domicile
    onCancel: () => void;
    onCreated: (matchId: number) => void;
};

function CreateMatchPage({ accountMenu, team, onCancel, onCreated }: CreateMatchPageProps) {
    // Recherche du club adverse
    const [clubName, setClubName] = useState("");
    const [opponentClub, setOpponentClub] = useState<ClubSummary | null>(null);
    const [opponentTeams, setOpponentTeams] = useState<Team[] | null>(null);
    const [searching, setSearching] = useState(false);
    const [searchError, setSearchError] = useState("");
    const [missingClub, setMissingClub] = useState(""); // le nom cherché, s'il n'existe pas dans PlayerScanner

    // Le match lui-même
    const [awayTeamId, setAwayTeamId] = useState("");   // "" = aucune équipe choisie
    const [ghostName, setGhostName] = useState<string | null>(null); // null = l'adversaire est une équipe de PlayerScanner
    const [matchDate, setMatchDate] = useState("");
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    // 1) Cherche le club adverse, puis 2) charge ses équipes
    async function searchOpponent() {
        const name = clubName.trim();
        if (name === "") return;

        setSearchError("");
        setMissingClub("");
        setGhostName(null);
        setSearching(true);
        setOpponentClub(null);
        setOpponentTeams(null);
        setAwayTeamId("");

        try {
            const clubResponse = await fetch(`/api/clubs/search/${encodeURIComponent(name)}`);
            if (clubResponse.status === 404) {
                setMissingClub(name);
                return;
            }
            if (!clubResponse.ok) {
                throw new Error(`Erreur ${clubResponse.status}`);
            }
            const club = (await clubResponse.json()) as ClubSummary;

            const teamsResponse = await fetch(`/api/clubs/${club.id}/teams`);
            if (!teamsResponse.ok) {
                throw new Error(`Erreur ${teamsResponse.status}`);
            }
            const teams = (await teamsResponse.json()) as Team[];

            setOpponentClub(club);
            // Une équipe ne peut pas jouer contre elle-même : on la retire de la liste
            setOpponentTeams(teams.filter((candidate) => candidate.id !== team.id));
        } catch {
            setSearchError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSearching(false);
        }
    }

    // L'adversaire n'est pas dans PlayerScanner : on passe au nom libre (pré-rempli, mais modifiable)
    function chooseGhostOpponent(name: string) {
        setAwayTeamId("");
        setGhostName(name);
    }

    // Entrée dans le champ du club = lancer la recherche (et pas créer le match)
    function handleClubKeyDown(event: KeyboardEvent<HTMLInputElement>) {
        if (event.key === "Enter") {
            event.preventDefault();
            void searchOpponent();
        }
    }

    async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        const formError = findFormError(event.currentTarget);
        if (formError !== null) {
            setError(formError);
            return;
        }
        setError("");
        setSaving(true);

        try {
            const response = await fetchWithCsrf("/api/matches", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                // On envoie soit l'équipe choisie, soit le nom de l'adversaire : jamais les deux
                body: JSON.stringify(ghostName !== null
                    ? { homeTeamId: team.id, opponentName: ghostName.trim(), matchDate }
                    : { homeTeamId: team.id, awayTeamId: Number(awayTeamId), matchDate }),
            });

            if (!response.ok) {
                setError(writeErrorMessage(response, "Le match n'a pas pu être créé. Vérifie les informations et réessaie."));
                return;
            }

            const createdMatch = (await response.json()) as { id: number };
            onCreated(createdMatch.id);
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSaving(false);
        }
    }

    return (
        <div className="page">
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <div className="header-actions">
                    <button type="button" className="button-quiet" onClick={onCancel}>
                        Retour à l'équipe
                    </button>
                    {accountMenu}
                </div>
            </header>

            <main className="create-match">
                <h1 className="page-title">Nouveau match</h1>
                <p className="create-match-home">
                    À domicile : <strong>{team.name}</strong>
                </p>

                <form className="match-form" noValidate onSubmit={handleSubmit}>
                    <label>
                        Club adverse
                        <span className="match-form-row">
                            <input
                                placeholder="Ex. : JS Lustinoise"
                                autoComplete="off"
                                value={clubName}
                                onChange={(event) => setClubName(event.target.value)}
                                onKeyDown={handleClubKeyDown}
                            />
                            <button type="button" className="button-quiet" disabled={searching} onClick={() => void searchOpponent()}>
                                {searching ? "Recherche…" : "Chercher"}
                            </button>
                        </span>
                    </label>
                    {searchError && <p className="message-error" role="alert">{searchError}</p>}

                    {missingClub && ghostName === null && (
                        <div className="club-missing">
                            <p>Aucun club « {missingClub} » sur PlayerScanner. Vérifie l'orthographe, ou joue contre lui quand même.</p>
                            <button type="button" className="button-quiet" onClick={() => chooseGhostOpponent(missingClub)}>
                                Jouer contre « {missingClub} »
                            </button>
                        </div>
                    )}

                    {ghostName === null && opponentTeams !== null && opponentTeams.length === 0 && (
                        <p>{opponentClub?.name} n'a pas d'autre équipe disponible.</p>
                    )}

                    {ghostName === null && opponentTeams !== null && opponentTeams.length > 0 && (
                        <label>
                            Équipe adverse ({opponentClub?.name})
                            <select required value={awayTeamId} onChange={(event) => setAwayTeamId(event.target.value)}>
                                <option value="">Choisir une équipe</option>
                                {opponentTeams.map((opponent) => (
                                    <option key={opponent.id} value={opponent.id}>{opponent.name}</option>
                                ))}
                            </select>
                        </label>
                    )}

                    {ghostName === null && opponentClub !== null && (
                        <button type="button" className="button-quiet" onClick={() => chooseGhostOpponent(opponentClub.name)}>
                            Mon adversaire n'est pas dans la liste
                        </button>
                    )}

                    {ghostName !== null && (
                        <>
                            <label>
                                Nom de l'adversaire
                                <input
                                    required
                                    maxLength={100}
                                    aria-describedby="ghost-hint"
                                    value={ghostName}
                                    onChange={(event) => setGhostName(event.target.value)}
                                />
                            </label>
                            <p id="ghost-hint" className="form-hint">
                                Il n'utilise pas PlayerScanner : sa composition restera vide.{" "}
                                <button type="button" className="button-quiet" onClick={() => setGhostName(null)}>Annuler</button>
                            </p>
                        </>
                    )}

                    <label>
                        Date et heure
                        <input
                            type="datetime-local"
                            required
                            value={matchDate}
                            onChange={(event) => setMatchDate(event.target.value)}
                        />
                    </label>

                    <button type="submit" disabled={saving || (ghostName === null && awayTeamId === "")}>
                        {saving ? "Création…" : "Créer le match"}
                    </button>
                    {error && <p className="message-error" role="alert">{error}</p>}
                </form>
            </main>
        </div>
    );
}

export default CreateMatchPage;
