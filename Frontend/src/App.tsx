import { useState } from "react";
import HomePage from "./Pages/HomePage";
import MatchPage from "./Pages/MatchPage";
import CreateMatchPage from "./Pages/CreateMatchPage";

type Page = "home" | "create" | "match";

function App() {
    const [page, setPage] = useState<Page>("home");
    const [matchId, setMatchId] = useState<number | null>(null);

    if (page === "create"){
        return (
            <CreateMatchPage onCancel={() => setPage("home")} onCreated={(newMatchId) =>{
                setMatchId(newMatchId);
                setPage("match");
            }}>
            </CreateMatchPage>
        )
    }

    if (page === "match" && matchId !== null){
        return (
            <MatchPage onBack={() => setPage("home")} matchId={matchId}></MatchPage>
        )
    }

    if (page === "home"){
        return (
            <HomePage onOpenMatch={() => setPage("match")} onCreateMatch={() => setPage("create")}></HomePage>
        )
    }
}

export default App;