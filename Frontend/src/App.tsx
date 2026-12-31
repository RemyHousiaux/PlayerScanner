import { useEffect, useState } from "react";
import AccountMenu from "./AccountMenu";
import { fetchCurrentUser } from "./api";
import HomePage from "./Pages/HomePage";
import ClubPage from "./Pages/ClubPage";
import MatchPage from "./Pages/MatchPage";
import CreateMatchPage from "./Pages/CreateMatchPage";
import TeamPage from "./Pages/TeamPage";
import LoginPage from "./Pages/LoginPage";
import RegisterPage from "./Pages/RegisterPage";
import type {ClubSummary, CurrentUser, Team} from "./types";

type Page = "home" | "club" | "create" | "match" | "team";

function App() {
    const [page, setPage] = useState<Page>("home");
    const [club, setClub] = useState<ClubSummary | null>(null);
    const [matchId, setMatchId] = useState<number | null>(null);
    const [team, setTeam] = useState<Team | null>(null);
    const [user, setUser] = useState<CurrentUser | null>(null); // null = visiteur non connecté
    const [authScreen, setAuthScreen] = useState<"login" | "register" | null>(null); // null = aucun des deux

    // Au chargement du site : le cookie de session est peut-être encore valable.
    // En cas d'erreur, on reste simplement visiteur.
    useEffect(() => {
        fetchCurrentUser().then(setUser).catch(() => setUser(null));
    }, []);

    function handleLoggedOut() {
        setUser(null);
        if (page === "create") {
            setPage("team"); // un visiteur ne peut pas créer de match
        }
    }

    function handleLoggedIn(loggedInUser: CurrentUser) {
        setUser(loggedInUser);
        setAuthScreen(null);
    }

    function handleTeamCreated(createdTeam: Team) {
        // Le créateur devient coach : on ajoute l'équipe à sa liste sans redemander /me au backend
        setUser((current) => current && { ...current, coachedTeamIds: [...current.coachedTeamIds, createdTeam.id] });
        setTeam(createdTeam);
        setPage("team");
    }

    function handleTeamDeleted(deletedTeamId: number) {
        setUser((current) => current && { ...current, coachedTeamIds: current.coachedTeamIds.filter((id) => id !== deletedTeamId) });
        setTeam(null);
        setClub(null); // le club a peut-être disparu avec sa dernière équipe
        setPage("home");
    }


    // La connexion ou l'inscription remplace l'écran sans changer `page` : après, on revient où on était
    if (authScreen === "login") {
        return (
            <LoginPage
                onCancel={() => setAuthScreen(null)}
                onRegisterClick={() => setAuthScreen("register")}
                onLoggedIn={handleLoggedIn}
            />
        )
    }

    if (authScreen === "register") {
        return (
            <RegisterPage
                onCancel={() => setAuthScreen(null)}
                onLoginClick={() => setAuthScreen("login")}
                onRegistered={handleLoggedIn}
            />
        )
    }

    const accountMenu = <AccountMenu user={user} onLoginClick={() => setAuthScreen("login")} onLoggedOut={handleLoggedOut} />;
    const coachedTeamIds = user?.coachedTeamIds ?? [];

    if (page === "create" && team !== null){
        return (
            <CreateMatchPage accountMenu={accountMenu} team={team} onCancel={() => setPage("team")} onCreated={(newMatchId) =>{
                setMatchId(newMatchId);
                setPage("match");
            }}>
            </CreateMatchPage>
        )
    }

    if (page === "match" && matchId !== null){
        return (
            <MatchPage accountMenu={accountMenu} onBack={() => setPage(team !== null ? "team" : "home")} matchId={matchId} coachedTeamIds={coachedTeamIds}></MatchPage>
        )
    }

    if (page === "club" && club !== null){
        return (
            <ClubPage accountMenu={accountMenu} isLoggedIn={user !== null} onTeamCreated={handleTeamCreated} club={club} onBack={() => setPage("home")} onTeamSelected={(clickedTeam) => {setTeam(clickedTeam); setPage("team")}}></ClubPage>
        )
    }


    if (page === "team" && team !== null){
        return (
        <TeamPage accountMenu={accountMenu} team={team} canEdit={coachedTeamIds.includes(team.id)} onBack={() => setPage("club")} onMatchSelected={(clickedMatchId) => {setMatchId(clickedMatchId); setPage("match")}} onCreateMatch={() => setPage("create")} onDeleted={() => handleTeamDeleted(team.id)}>
        </TeamPage>
        )
    }


    if (page === "home"){
        return (
            <HomePage
                accountMenu={accountMenu}
                isLoggedIn={user !== null}
                onClubFound={(foundClub) => {
                    setClub(foundClub);
                    setPage("club");
                }}>
            </HomePage>
        )
    }
}

export default App;
