import { useState } from "react";
import HomePage from "./Pages/HomePage";
import ClubPage from "./Pages/ClubPage";
import MatchPage from "./Pages/MatchPage";
import CreateMatchPage from "./Pages/CreateMatchPage";
import type { ClubSummary } from "./types";

type Page = "home" | "club" | "create" | "match";

function App() {
    const [page, setPage] = useState<Page>("home");
    const [club, setClub] = useState<ClubSummary | null>(null);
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

    if (page === "club" && club !== null){
        return (
            <ClubPage club={club} onBack={() => setPage("home")}></ClubPage>
        )
    }

    if (page === "home"){
        return (
            <HomePage
                canOpenMatch={matchId !== null}
                onOpenMatch={() => setPage("match")}
                onCreateMatch={() => setPage("create")}
                onClubFound={(foundClub) => {
                    setClub(foundClub);
                    setPage("club");
                }}>
            </HomePage>
        )
    }
}

export default App;
