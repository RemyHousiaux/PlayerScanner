import {useState, type KeyboardEvent, type ReactNode, type SubmitEvent, useEffect} from "react";
import { createMatch, fetchClubTeams} from "../api";
import type { ClubSummary, Team } from "../types";
import {useClubSearch} from "../useClubSearch";
import { findFormError } from "../formValidation";
import PageHeader from "../PageHeader";
import "./Pages.css";

type CreateMatchPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    team: Team;                             // l'équipe du coach, celle de la page
    onCancel: () => void;
    onCreated: (matchId: number) => void;
};

function CreateMatchPage({ accountMenu, team, onCancel, onCreated }: CreateMatchPageProps) {
    // Recherche du club adverse
    const [clubName, setClubName] = useState("");
    const [opponentClub, setOpponentClub] = useState<ClubSummary | null>(null); // null = pas encore choisi
    const [opponentTeams, setOpponentTeams] = useState<Team[] | null>(null);
    const [teamsError, setTeamsError] = useState("");


    // Le match lui-même
    const [atHome, setAtHome] = useState(true);
    const [opponentTeamId, setOpponentTeamId] = useState("");   // "" = aucune équipe choisie
    const [ghostName, setGhostName] = useState<string | null>(null); // null = l'adversaire est une équipe de PlayerScanner
    const [matchDate, setMatchDate] = useState("");
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState("");

    // 1) Cherche les clubs pendant la saisie. Une fois l'adversaire choisi, il n'y a plus rien à chercher
    const opponentChosen = opponentClub !== null || ghostName !== null;
    const { results, searching, failed } = useClubSearch(opponentChosen ? "" : clubName);

    // 2) Charge les équipes du club choisi
    useEffect(() => {
        if (opponentClub === null) return;

        let outdated = false; // vrai si on a choisi un autre club pendant qu'on attendait la réponse
        fetchClubTeams(opponentClub.id)
            .then((teams) => {
                // Une équipe ne peut pas jouer contre elle-même : on la retire de la liste
                if (!outdated) setOpponentTeams(teams.filter((candidate) => candidate.id !== team.id));
            })
            .catch(() => {
                if (!outdated) setTeamsError("Les équipes de ce club n'ont pas pu être chargées. Réessaie.");
            });

        return () => {
            outdated = true;
        };
    }, [opponentClub, team.id]);

    // Le texte du club change : on oublie l'adversaire choisi avant
    function changeClubName(name: string) {
        setClubName(name);
        setOpponentClub(null);
        setOpponentTeams(null);
        setOpponentTeamId("");
        setGhostName(null);
        setTeamsError("");
    }

    function chooseClub(club: ClubSummary) {
        changeClubName(club.name);
        setOpponentClub(club);
    }


    // L'adversaire n'est pas dans PlayerScanner : on passe au nom libre (pré-rempli, mais modifiable)
    function chooseGhostOpponent(name: string) {
        setOpponentTeamId("");
        setGhostName(name);
    }

    // Entrée dans le champ du club = choisir le club s'il n'y en a qu'un (et pas créer le match)
    function handleClubKeyDown(event: KeyboardEvent<HTMLInputElement>) {
        if (event.key === "Enter") {
            event.preventDefault();
            if (results?.clubs.length === 1) {
                chooseClub(results.clubs[0]);
            }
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
            const result = await createMatch({
                teamId: team.id,
                atHome,
                // On envoie soit l'équipe choisie, soit le nom de l'adversaire : jamais les deux
                ...(ghostName !== null
                    ? { opponentName: ghostName.trim() }
                    : { opponentTeamId: Number(opponentTeamId) }),
                matchDate,
            });

            if ("error" in result) {
                setError(result.error);
                return;
            }
            onCreated(result.matchId);
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSaving(false);
        }
    }

    return (
        <div className="page">
            <PageHeader backLabel="Retour à l'équipe" onBack={onCancel} accountMenu={accountMenu} />

            <main className="create-match">
                <h1 className="page-title">Nouveau match</h1>
                <p className="create-match-home">
                    Ton équipe : <strong>{team.name}</strong>
                </p>

                <form className="match-form" noValidate onSubmit={handleSubmit}>
                    {/* fieldset + legend : le titre commun aux deux boutons radio, lu par les lecteurs d'écran */}
                    <fieldset className="match-side">
                        <legend>Ton équipe joue</legend>
                        <label className="match-side-option">
                            <input type="radio" name="side" checked={atHome} onChange={() => setAtHome(true)} />
                            À domicile
                        </label>
                        <label className="match-side-option">
                            <input type="radio" name="side" checked={!atHome} onChange={() => setAtHome(false)} />
                            À l'extérieur
                        </label>
                    </fieldset>

                    <label>
                        Club adverse
                        <input
                            placeholder="Ex. : JS Lustinoise"
                            autoComplete="off"
                            maxLength={100}
                            value={clubName}
                            onChange={(event) => changeClubName(event.target.value)}
                            onKeyDown={handleClubKeyDown}
                        />
                    </label>
                    {searching && <p>Recherche…</p>}
                    {failed && <p className="message-error" role="alert">Le serveur ne répond pas. Réessaie dans un instant.</p>}
                    {teamsError && <p className="message-error" role="alert">{teamsError}</p>}

                    {results !== null && results.clubs.length > 0 && (
                        <ul className="club-results">
                            {results.clubs.map((club) => (
                                <li key={club.id}>
                                    <button type="button" onClick={() => chooseClub(club)}>{club.name}</button>
                                </li>
                            ))}
                        </ul>
                    )}

                    {results !== null && (
                        <div className="club-missing">
                            {results.clubs.length === 0 && <p>Aucun club ne contient « {results.text} ». Tu peux jouer contre lui quand même.</p>}
                            <button type="button" className="button-quiet" onClick={() => chooseGhostOpponent(results.text)}>
                                {results.clubs.length === 0 ? `Jouer contre « ${results.text} »` : "Mon adversaire n'est pas dans la liste"}
                            </button>
                        </div>
                    )}


                    {ghostName === null && opponentTeams !== null && opponentTeams.length === 0 && (
                        <p>{opponentClub?.name} n'a pas d'autre équipe disponible.</p>
                    )}

                    {ghostName === null && opponentTeams !== null && opponentTeams.length > 0 && (
                        <label>
                            Équipe adverse ({opponentClub?.name})
                            <select required value={opponentTeamId} onChange={(event) => setOpponentTeamId(event.target.value)}>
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

                    <button type="submit" disabled={saving || (ghostName === null && opponentTeamId === "")}>
                        {saving ? "Création…" : "Créer le match"}
                    </button>
                    {error && <p className="message-error" role="alert">{error}</p>}
                </form>
            </main>
        </div>
    );
}

export default CreateMatchPage;
