import { useEffect, useState, type ReactNode } from "react";
import PlayerActions from "../PlayerActions";
import OpponentPicker from "../OpponentPicker";
import {addAction, changeMatchStatus, deleteAction, fetchWithCsrf, linkOpponent, writeErrorMessage, fetchMatch} from "../api";
import type {ActionType, Match, MatchStatus, StatusChange} from "../types";
import Pitch from "../Pitch";
import TeamSheet from "../TeamSheet";
import PlayerPicker from "../PlayerPicker";
import PageHeader from "../PageHeader";
import "./Pages.css";
import "./MatchPage.css";

type MatchPageProps = {
    accountMenu: ReactNode; // les boutons de connexion, fournis par App
    matchId: number;
    coachedTeamIds: number[]; // les équipes du coach connecté (vide pour un visiteur)
    onBack: () => void;
};

const statusLabels: Record<MatchStatus, string> = {
    PROGRAMME: "Programmé",
    EN_COURS: "En cours",
    MI_TEMPS: "Mi-temps",
    FINI: "Terminé",
    ANNULE: "Annulé",
};

function MatchPage({ accountMenu, matchId, coachedTeamIds, onBack }: MatchPageProps) {
    const [match, setMatch] = useState<Match | null>(null);
    const [error, setError] = useState("");
    const [side, setSide] = useState<"home" | "away">("home"); // l'équipe affichée
    const [selectedSlot, setSelectedSlot] = useState<number | null>(null); // le rond cliqué
    const [selectedPlayerId, setSelectedPlayerId] = useState<number | null>(null); // le joueur sorti cliqué
    const [replacing, setReplacing] = useState(false);// vrai si le coach a cliqué sur « Remplacer »
    const [linking, setLinking] = useState(false); // vrai si la fenêtre « Relier à la vraie équipe » est ouverte
    const [sending, setSending] = useState(false); // vrai pendant l'envoi d'une action

    useEffect(() => {
        fetchMatch(matchId)
            .then((data: Match) => {
                setMatch(data);
                // Un coach qui joue à l'extérieur voit d'abord sa propre équipe
                if (!coachedTeamIds.includes(data.homeTeam.id) && coachedTeamIds.includes(data.awayTeam.id)) {
                    setSide("away");
                }
            })
            .catch(() => setError("Le match n'a pas pu être chargé."));
        // coachedTeamIds n'est lu qu'au chargement : changer de compte ne recharge pas le match
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [matchId]);

// Tant que la page est affichée, on redemande le match au backend toutes les 15 secondes
    useEffect(() => {
        if (!match) return;

        let outdated = false; // vrai si le match a changé pendant qu'on attendait la réponse
        const timer = setInterval(() => {
            if (document.hidden) return; // onglet caché : inutile de demander
            fetchMatch(match.id)
                .then((data) => {
                    if (!outdated) setMatch(data);
                })
                .catch(() => {}); // pas de réseau : on réessaie au prochain tour
        }, 15000);

        return () => {
            outdated = true;
            clearInterval(timer);
        };
    }, [match]);


    if (!match) {
        return (
            <div className="page">
                <PageHeader backLabel="Retour" onBack={onBack} accountMenu={accountMenu} />
                {error ? <p className="message-error" role="alert">{error}</p> : <p>Chargement du match…</p>}
            </div>
        );
    }

    const team = side === "home" ? match.homeTeam : match.awayTeam;
    const canEdit = coachedTeamIds.includes(team.id); // dépend de l'équipe affichée : on ne touche pas à l'adversaire
    const canManageMatch = coachedTeamIds.includes(match.homeTeam.id) || coachedTeamIds.includes(match.awayTeam.id);
    const ghostTeam = [match.homeTeam, match.awayTeam].find((candidate) => candidate.ghost); // undefined s'il n'y en a pas
    const myTeamId = match.homeTeam.ghost ? match.awayTeam.id : match.homeTeam.id;
    const playersInMatch = match.players.filter((player) => player.teamId === team.id);
    const placedPlayers = playersInMatch.filter((player) => player.slot !== null);


    // Le joueur dont on ouvre la fenêtre (undefined si le rond cliqué est vide)
    const selectedPlayer = selectedPlayerId !== null
        // un joueur sorti a été cliqué dans la liste : il n'a plus de rond, on le cherche par son id
        ? playersInMatch.find((player) => player.playerId === selectedPlayerId)
        // sinon, on cherche le joueur placé dans le rond cliqué
        : placedPlayers.find((player) => player.slot === selectedSlot);

    function openSlot(slot: number){
        setError("")//une ancienne erreur ne doit pas apparaître dans la fenêtre
        setReplacing(false);
        setSelectedSlot(slot);
    }

    function openPlayer(playerId: number) {
        setError("");
        setReplacing(false);
        setSelectedPlayerId(playerId);
    }

    // Ferme la fenêtre, qu'elle ait été ouverte par un rond ou par un joueur sorti
    function closeWindow() {
        setSelectedSlot(null);
        setSelectedPlayerId(null);
    }

    async function handleAddAction(playerId: number, actionType: ActionType) {
        setError("");
        setSending(true);
        try {
            const result = await addAction(matchId, playerId, actionType);
            if ("error" in result) {
                setError(result.error);
                return;
            }
            setMatch(result.match); // redessine le terrain et la fenêtre
            closeWindow();
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        }finally {
            setSending(false);
        }
    }

    async function handleDeleteAction(actionId: number){
        setError("");
        setSending(true);
        try {
            const result = await deleteAction(matchId,actionId);
            if ("error" in result) {
                setError(result.error);
                return;
            }
            setMatch(result.match);
            closeWindow();
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.")
        }finally {
            setSending(false);
        }
    }

    async function handleChangeStatus(matchId: number, change: StatusChange){
        setError("");
        try{
            const result = await changeMatchStatus(matchId, change);
            if ("error" in result){
                setError(result.error);
                return;
            }
            setMatch(result.match);
        } catch {
        setError("Le serveur ne répond pas. Réessaie dans un instant.")
        }
    }

    function openLinking() {
        setError("");
        setLinking(true);
    }

    async function handleLinkOpponent(teamId: number) {
        setError("");
        setSending(true);
        try {
            const result = await linkOpponent(matchId, teamId);
            if ("error" in result) {
                setError(result.error);
                return;
            }
            setMatch(result.match); // la vraie équipe remplace le fantôme
            setLinking(false);
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSending(false);
        }
    }


    // playerId = le joueur à mettre dans le rond, ou null pour vider le rond
    async function updateSlot(playerId: number | null) {
        const url = `/api/matches/${matchId}/teams/${team.id}/lineup/${selectedSlot}`;
        setSelectedSlot(null); // ferme la fenêtre
        setError("");

        try {
            const response = playerId === null
                ? await fetchWithCsrf(url, { method: "DELETE" })
                : await fetchWithCsrf(url, {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ playerId }),
                });
            if (!response.ok) {
                setError(writeErrorMessage(response, "La composition n'a pas pu être enregistrée. Réessaie."));
                return;
            }
            setMatch((await response.json()) as Match); // le backend renvoie le match à jour
        } catch {
            setError("Le serveur ne répond pas. Réessaie dans un instant.");
        }
    }

    return (
        <div className="page">
            <PageHeader backLabel="Retour" onBack={onBack} accountMenu={accountMenu} />

            <main className="match">
                <div className="match-info">

                    <h1 className="match-title">{match.homeTeam.name} – {match.awayTeam.name}</h1>
                    {match.status !== "PROGRAMME" && (
                        <p className="match-score">{match.homeScore} – {match.awayScore}</p>
                    )}
                    <p>
                        {new Date(match.matchDate).toLocaleString("fr-BE", { dateStyle: "long", timeStyle: "short" })}
                        {" · "}
                        {statusLabels[match.status]}
                    </p>

                    {canManageMatch && match.status === "PROGRAMME" && ghostTeam && (
                        <button type="button" className="button-quiet" onClick={openLinking}>
                            Relier à la vraie équipe
                        </button>
                    )}

                    {canManageMatch && match.status === "PROGRAMME" && (
                        <button type="button" className="button-quiet" onClick={() => handleChangeStatus(matchId, "start")}>
                            Démarrer le match
                        </button>
                    )}

                    {canManageMatch && match.status === "EN_COURS" && (
                        <button type="button" className="button-quiet" onClick={() => handleChangeStatus(matchId, "pause")}>
                            Mi-temps
                        </button>
                    )}

                    {canManageMatch && (match.status === "FINI" || match.status === "MI_TEMPS") && (
                        <button type="button" className="button-quiet" onClick={() => handleChangeStatus(matchId, "resume")}>
                            Reprendre le match
                        </button>
                    )}

                    {canManageMatch && match.status === "EN_COURS" && (
                        <button
                            type="button"
                            className="button-quiet"
                            onClick={() => {
                                if (window.confirm("Terminer le match ?")) {
                                    handleChangeStatus(matchId,"end");
                                }
                            }}
                        >
                            Terminer le match
                        </button>
                    )}


                    <div className="match-sides" role="group" aria-label="Équipe affichée">
                        <button type="button" aria-pressed={side === "home"} onClick={() => setSide("home")}>
                            {match.homeTeam.name}
                        </button>
                        <button type="button" aria-pressed={side === "away"} onClick={() => setSide("away")}>
                            {match.awayTeam.name}
                        </button>
                    </div>

                    {team.ghost && (
                        <p>Cette équipe n'utilise pas PlayerScanner : sa composition n'est pas renseignée.</p>
                    )}
                    {canEdit && <p>Clique sur un rond pour placer un joueur.</p>}

                    {error && <p className="message-error" role="alert">{error}</p>}
                </div>

                <div>
                    <Pitch players={placedPlayers} canEdit={canEdit} onSlotClick={openSlot} />
                    {!team.ghost && <TeamSheet key={team.id} teamId={team.id} players={playersInMatch} canEdit={canEdit} onPlayerClick={openPlayer} />}
                </div>
            </main>

            {linking && ghostTeam && (
                <OpponentPicker
                    myTeamId={myTeamId}
                    ghostName={ghostTeam.name}
                    error={error}
                    sending={sending}
                    onPick={handleLinkOpponent}
                    onClose={() => setLinking(false)}
                />
            )}

            {selectedPlayer && !replacing && (
                <PlayerActions
                    player={selectedPlayer}
                    error={error}
                    sending={sending}
                    onAdd={(actionType) => handleAddAction(selectedPlayer.playerId, actionType)}
                    onDelete={handleDeleteAction}
                    onReplace={() => setReplacing(true)}
                    onClose={closeWindow}
                />
            )}

            {selectedSlot !== null && (!selectedPlayer || replacing) && (
                <PlayerPicker
                    teamId={team.id}
                    placedPlayers={placedPlayers}
                    currentPlayer={selectedPlayer}
                    onPick={(playerId) => updateSlot(playerId)}
                    onRemove={() => updateSlot(null)}
                    onClose={closeWindow}
                />
            )}

        </div>
    );
}

export default MatchPage;
