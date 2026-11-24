import { useState } from "react";
import HomePage from "./Pages/HomePage";
import MatchPage from "./Pages/MatchPage";

function App() {
    const [showMatch, setShowMatch] = useState(false);

    return showMatch ? (
        <MatchPage onBack={() => setShowMatch(false)} />
    ) : (
        <HomePage onOpenMatch={() => setShowMatch(true)} />
    );
}

export default App;