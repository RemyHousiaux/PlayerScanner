import { useState, type FormEvent, type ReactNode } from "react";
import PitchScan from "../PitchScan";
import { fetchWithCsrf, readWriteError } from "../api";
import type { ClubSummary } from "../types";
import { findFormError } from "../formValidation";
import "./Pages.css";

type HomePageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    isLoggedIn: boolean; // un coach connecté peut créer le club qu'il ne trouve pas
    onClubFound: (club: ClubSummary) => void;
};

function HomePage({ accountMenu, isLoggedIn, onClubFound }: HomePageProps) {
    const [searchText, setSearchText] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const [missingClub, setMissingClub] = useState(""); // le nom cherché, s'il n'existe pas encore
    const [creating, setCreating] = useState(false);

    async function handleSearch(event: FormEvent<HTMLFormElement>) {
        event.preventDefault(); // Empêche le navigateur de recharger la page
        const formError = findFormError(event.currentTarget);
        if (formError !== null) {
            setError(formError);
            return;
        }
        const clubName = searchText.trim();
        if (clubName === "") return;

        setError("");
        setMissingClub("");
        setLoading(true);

        try {
            // encodeURIComponent permet d'avoir des espaces dans le nom du club
            const response = await fetch(`/api/clubs/search/${encodeURIComponent(clubName)}`);
            if (response.status === 404) {
                setMissingClub(clubName);
                return;
            }
            if (!response.ok) {
                throw new Error(`Erreur ${response.status}`);
            }
            onClubFound((await response.json()) as ClubSummary);
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setLoading(false);
        }
    }
    async function createClub() {
        setError("");
        setCreating(true);
        try {
            const response = await fetchWithCsrf("/api/clubs", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name: missingClub }),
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
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <div className="header-actions">
                    {accountMenu}
                </div>
            </header>

            <main className="home">
                <div className="home-content">
                    <h1 className="page-title">Les joueurs de ton club, match après match.</h1>
                    <p className="home-intro">
                        PlayerScanner réunit les équipes et les feuilles de match du football amateur.
                        Le coach encode, les supporters suivent les matches.
                    </p>

                    <form className="search" noValidate onSubmit={handleSearch}>
                        <label htmlFor="club-search">Rechercher un club</label>
                        <div className="search-row">
                            <input
                                id="club-search"
                                placeholder="Ex. : RFC Bioul"
                                autoComplete="off"
                                required
                                value={searchText}
                                onChange={(event) => setSearchText(event.target.value)}
                            />
                            <button type="submit" disabled={loading}>
                                {loading ? "Recherche…" : "Chercher"}
                            </button>
                        </div>
                        {missingClub && (
                            <div className="club-missing" role="status">
                                <p>Aucun club ne s'appelle « {missingClub} ». Vérifie l'orthographe.</p>
                                {isLoggedIn ? (
                                    <button type="button" className="button-quiet" disabled={creating} onClick={() => void createClub()}>
                                        {creating ? "Création…" : `Créer le club « ${missingClub} »`}
                                    </button>
                                ) : (
                                    <p>Tu es coach de ce club ? Connecte-toi pour le créer.</p>
                                )}
                            </div>
                        )}
                        {error && <p className="message-error" role="alert">{error}</p>}
                    </form>
                </div>

                <PitchScan />
            </main>
        </div>
    );
}

export default HomePage;
