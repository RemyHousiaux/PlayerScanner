import { useState, type FormEvent } from "react";

type CreateMatchPageProps = {
    onCancel: () => void;
    onCreated: (matchId: number) => void;
};

function CreateMatchPage({ onCancel, onCreated }: CreateMatchPageProps) {
    const [homeTeamId, setHomeTeamId] = useState("");
    const [awayTeamId, setAwayTeamId] = useState("");
    const [matchDate, setMatchDate] = useState("");
    const [error, setError] = useState("");
    const [saving, setSaving] = useState(false);

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setError("");
        setSaving(true);

        try {
            const response = await fetch("http://localhost:8080/api/matches", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    homeTeamId: Number(homeTeamId),
                    awayTeamId: Number(awayTeamId),
                    matchDate,
                }),
            });

            if (!response.ok) {
                throw new Error(`Could not create match (${response.status})`);
            }

            const createdMatch: { id: number } = await response.json();
            onCreated(createdMatch.id);
        } catch (requestError) {
            setError(
                requestError instanceof Error
                    ? requestError.message
                    : "Something went wrong",
            );
        } finally {
            setSaving(false);
        }
    }

    return (
        <main>
            <h1>Create a match</h1>

            <form onSubmit={handleSubmit}>
                <label>
                    Home team ID
                    <input
                        type="number"
                        min="1"
                        required
                        value={homeTeamId}
                        onChange={(event) => setHomeTeamId(event.target.value)}
                    />
                </label>

                <label>
                    Away team ID
                    <input
                        type="number"
                        min="1"
                        required
                        value={awayTeamId}
                        onChange={(event) => setAwayTeamId(event.target.value)}
                    />
                </label>

                <label>
                    Match date
                    <input
                        type="datetime-local"
                        required
                        value={matchDate}
                        onChange={(event) => setMatchDate(event.target.value)}
                    />
                </label>

                <button type="submit" disabled={saving}>
                    {saving ? "Creating…" : "Create match"}
                </button>
                <button type="button" onClick={onCancel}>
                    Cancel
                </button>
            </form>

            {error && <p role="alert">{error}</p>}
        </main>
    );
}

export default CreateMatchPage;