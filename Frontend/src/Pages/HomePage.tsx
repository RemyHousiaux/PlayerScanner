import {useState, type FormEvent} from "react";
import type { ClubSummary, Team } from "../types";

type HomePageProps = {
    onOpenMatch: () => void;
    onCreateMatch: ()=> void;
};

function HomePage({ onOpenMatch, onCreateMatch }: HomePageProps) {
    const [searchText, setSearchText] = useState("");
    const [club, setClub] = useState<ClubSummary | null>(null);
    const [teams, setTeams] = useState<Team[]>([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    async function handleSearch(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();  // Keep the browser from reloading the page
        setError("");         // Clear any previous error
        setClub(null);        // Clear the previous search result
        setTeams([]);           // Clear the previous team list
        setLoading(true);       // Show that the new search is in progress

        try {
            const clubResponse = await fetch((`http://localhost:8080/api/clubs/search/${encodeURIComponent(searchText)}`)); //encodeURIComponent allows to put spaces in the name of the club
            if (!clubResponse.ok) {
                throw new Error(`Recherche du club échouée (${clubResponse.status})`);
            }
            const foundClub = (await clubResponse.json()) as ClubSummary;

            const teamsResponse = await fetch(`http://localhost:8080/api/clubs/${foundClub.id}/teams`);
            if (!teamsResponse.ok) {
                throw new Error(`Les équipes n'ont pas su être chargées. (${teamsResponse.status}`);
            }
            const foundTeams = (await teamsResponse.json()) as Team[];

            setClub(foundClub);
            setTeams(foundTeams);

        } catch (requestError) {
            setError(requestError instanceof Error ? requestError.message : "Quelque chose n'a pas été");
        } finally {
            setLoading(false);
        }
    }

    return (
        <main>
            <h1>Player Scanner</h1>

            <form onSubmit={handleSearch}><label htmlFor="club-search">Rechercher un club</label>
                <input id={"club-search"} value={searchText} onChange={event => setSearchText(event.target.value)}
                       required/>
                <button type={"submit"} disabled={loading}>
                    {loading ? "Recherche..." : "Chercher"}
                </button>
            </form>

            {error && <p role="alert">{error}</p>}

            {club && (
                <section>
                    <h2>{club.name}</h2>
                    <h3>Teams</h3>

                    {teams.length === 0 ? (
                        <p>No teams found for this club.</p>
                    ) : (
                        <ul>
                            {teams.map((team) => (
                                <li key={team.id}>{team.name}</li>
                            ))}
                        </ul>
                    )}
                </section>
            )}

            <nav>
                <button type="button" onClick={onOpenMatch}>
                    Open match
                </button>
                <button type="button" onClick={onCreateMatch}>
                    Create a match
                </button>
            </nav>
        </main>
    );
}

export default HomePage;
