import { useEffect, useState } from "react";
import MatchSheet from "./MatchSheet";

function App() {
  const [match, setMatch] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    fetch("http://localhost:8080/api/matches/1")
        .then((response) => {
          if (!response.ok) {
            throw new Error(`Request failed: ${response.status}`);
          }
          return response.json();
        })
        .then(setMatch)
        .catch((error) => setError(error.message));
  }, []);

  if (error) return <p>Could not load match: {error}</p>;
  if (!match) return <p>Loading match…</p>;

  return <MatchSheet match={match} />;
}

export default App;