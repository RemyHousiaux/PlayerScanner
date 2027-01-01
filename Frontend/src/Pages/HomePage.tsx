import { useState, type ReactNode, type SubmitEvent } from "react";
import PitchScan from "../PitchScan";
import { fetchWithCsrf, readWriteError} from "../api";
import type { ClubSummary } from "../types";
import { useClubSearch } from "../useClubSearch";
import PageHeader from "../PageHeader";
import "./Pages.css";

type HomePageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    isLoggedIn: boolean; // un coach connecté peut créer le club qu'il ne trouve pas
    onClubFound: (club: ClubSummary) => void;
};

function HomePage({ accountMenu, isLoggedIn, onClubFound }: HomePageProps) {
    const [searchText, setSearchText] = useState("");
    const [error, setError] = useState("");
    const [creating, setCreating] = useState(false);

    const { results, searching, failed } = useClubSearch(searchText);
    const alreadyExists = results?.clubs.some((club) => club.name.toLowerCase() === results.text.toLowerCase());

    // Touche Entrée : ouvre le club s'il n'y en a qu'un
    function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        if (results?.clubs.length === 1) {
            onClubFound(results.clubs[0]);
        }
    }


    async function createClub(name: string) {
        setError("");
        setCreating(true);
        try {
            const response = await fetchWithCsrf("/api/clubs", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name }),
            });
            if (!response.ok) {
                setError(await readWriteError(response, "Le club n'a pas pu être créé. Réessaie."));
                return;
            }
            onClubFound((await response.json()) as ClubSummary); // on ouvre directement la page du nouveau club
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setCreating(false);
        }
    }

    return (
        <div className="page">
            <PageHeader accountMenu={accountMenu} />

            <main className="home">
                <div className="home-content">
                    <h1 className="page-title">Les joueurs de ton club, match après match.</h1>
                    <p className="home-intro">
                        PlayerScanner réunit les équipes et les feuilles de match du football amateur.
                        Le coach encode, les supporters suivent les matches.
                    </p>

                    <form className="search" noValidate onSubmit={handleSubmit}>
                        <label htmlFor="club-search">Rechercher un club</label>
                        <div className="search-row">
                            <input
                                id="club-search"
                                placeholder="Ex. : RFC Bioul"
                                autoComplete="off"
                                maxLength={100}
                                value={searchText}
                                onChange={(event) => {
                                    setSearchText(event.target.value);
                                    setError("");
                                }}
                            />
                        </div>

                        {searching && <p className="search-status">Recherche…</p>}

                        {results !== null && results.clubs.length > 0 && (
                            <ul className="club-results">
                                {results.clubs.map((club) => (
                                    <li key={club.id}>
                                        <button type="button" onClick={() => onClubFound(club)}>{club.name}</button>
                                    </li>
                                ))}
                            </ul>
                        )}

                        {results !== null && !alreadyExists && (
                            <div className="club-missing" role="status">
                                {results.clubs.length === 0 && <p>Aucun club ne contient « {results.text} ».</p>}
                                {isLoggedIn ? (
                                    <button type="button" className="button-quiet" disabled={creating} onClick={() => void createClub(results.text)}>
                                        {creating ? "Création…" : `Créer le club « ${results.text} »`}
                                    </button>
                                ) : (
                                    results.clubs.length === 0 && <p>Tu es coach de ce club ? Connecte-toi pour le créer.</p>
                                )}
                            </div>
                        )}
                        {failed && <p className="message-error" role="alert">Le serveur ne répond pas. Réessaie dans un instant.</p>}
                        {error && <p className="message-error" role="alert">{error}</p>}
                    </form>
                </div>

                <PitchScan />
            </main>
        </div>
    );
}

export default HomePage;
