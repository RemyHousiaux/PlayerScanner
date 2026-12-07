import { useEffect, useState } from "react";
import MatchSheet from "../MatchSheet";
import type { Match } from "../types";

type MatchPageProps = {
    onBack: () => void;
    matchId: number;
};


function MatchPage({ onBack, matchId }: MatchPageProps ){
    const [error, setError] = useState("");
    const [match, setMatch] = useState<Match | null>(null);

    useEffect(() => {
        fetch(`http://localhost:8080/api/matches/${matchId}`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Request failed: ${response.status}`);
                }
                return response.json();
            })
            .then((data: Match) => setMatch(data))
            .catch((error: Error) => setError(error.message));
    }, [matchId]);

    if (error) return <p>Could not load match: {error}</p>;
    if (!match) return <p>Loading match…</p>;

    return (
        <>
            <button onClick={onBack}>Back to home</button>
            <MatchSheet match={match} />
        </>);
}

export default MatchPage;