import { useState } from "react";
import HomePage from "./Pages/HomePage";
import ClubPage from "./Pages/ClubPage";
import MatchPage from "./Pages/MatchPage";
import CreateMatchPage from "./Pages/CreateMatchPage";
import TeamPage from "./Pages/TeamPage";
import type {ClubSummary, Team} from "./types";

type Page = "home" | "club" | "create" | "match" | "team";

function App() {
    const [page, setPage] = useState<Page>("home");
    const [club, setClub] = useState<ClubSummary | null>(null);
    const [matchId, setMatchId] = useState<number | null>(null);
    const [team, setTeam] = useState<Team | null>(null);


    if (page === "create" && team !== null){
        return (
            <CreateMatchPage team={team} onCancel={() => setPage("team")} onCreated={(newMatchId) =>{
                setMatchId(newMatchId);
                setPage("match");
            }}>
            </CreateMatchPage>
        )
    }

    if (page === "match" && matchId !== null){
        return (
            // canEdit : à remplacer par « l'utilisateur est le coach » quand la connexion existera
            <MatchPage onBack={() => setPage(team !== null ? "team" : "home")} matchId={matchId} canEdit={true}></MatchPage>
        )
    }

    if (page === "club" && club !== null){
        return (
            <ClubPage club={club} onBack={() => setPage("home")} onTeamSelected={(clickedTeam) => {setTeam(clickedTeam); setPage("team")}}></ClubPage>
        )
    }


    if (page === "team" && team !== null){
        return (
        <TeamPage team={team} onBack={() => setPage("club")} onMatchSelected={(clickedMatchId) => {setMatchId(clickedMatchId); setPage("match")}} onCreateMatch={() => setPage("create")}>
        </TeamPage>
        )
    }


    if (page === "home"){
        return (
            <HomePage
                onClubFound={(foundClub) => {
                    setClub(foundClub);
                    setPage("club");
                }}>
            </HomePage>
        )
    }
}

export default App;
