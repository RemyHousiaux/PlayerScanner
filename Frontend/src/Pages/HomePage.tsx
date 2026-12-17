import { useState, type FormEvent, type ReactNode } from "react";
import PitchScan from "../PitchScan";
import type { ClubSummary } from "../types";
import "./Pages.css";

type HomePageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    onClubFound: (club: ClubSummary) => void;
};

function HomePage({ accountMenu, onClubFound }: HomePageProps) {
    const [searchText, setSearchText] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    async function handleSearch(event: FormEvent<HTMLFormElement>) {
        event.preventDefault(); // Empêche le navigateur de recharger la page
        const clubName = searchText.trim();
        if (clubName === "") return;

        setError("");
        setLoading(true);

        try {
            // encodeURIComponent permet d'avoir des espaces dans le nom du club
            const response = await fetch(`/api/clubs/search/${encodeURIComponent(clubName)}`);
            if (!response.ok) {
                setError(`Impossible de trouver « ${clubName} ». Vérifie le nom exact du club, majuscules comprises.`);
                return;
            }
            onClubFound((await response.json()) as ClubSummary);
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setLoading(false);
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

                    <form className="search" onSubmit={handleSearch}>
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
                        {error && <p className="message-error" role="alert">{error}</p>}
                    </form>
                </div>

                <PitchScan />
            </main>
        </div>
    );
}

export default HomePage;
