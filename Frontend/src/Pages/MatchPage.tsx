import { useEffect, useState, type ReactNode } from "react";
import Pitch from "../Pitch";
import PlayerPicker from "../PlayerPicker";
import { fetchWithCsrf, writeErrorMessage } from "../api";
import type { Match, MatchStatus } from "../types";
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

    useEffect(() => {
        fetch(`/api/matches/${matchId}`)
            .then((response) => {
                if (!response.ok) {
                    throw new Error(`Erreur ${response.status}`);
                }
                return response.json();
            })
            .then((data: Match) => setMatch(data))
            .catch(() => setError("Le match n'a pas pu être chargé."));
    }, [matchId]);

    if (!match) {
        return (
            <div className="page">
                <header className="page-header">
                    <span className="brand">PlayerScanner</span>
                    <div className="header-actions">
                        <button type="button" className="button-quiet" onClick={onBack}>Retour</button>
                        {accountMenu}
                    </div>
                </header>
                {error ? <p className="message-error" role="alert">{error}</p> : <p>Chargement du match…</p>}
            </div>
        );
    }

    const team = side === "home" ? match.homeTeam : match.awayTeam;
    const canEdit = coachedTeamIds.includes(team.id); // dépend de l'équipe affichée : on ne touche pas à l'adversaire
    const playersInMatch = match.players.filter((player) => player.teamId === team.id);
    const placedPlayers = playersInMatch.filter((player) => player.slot !== null);
    const otherPlayers = playersInMatch.filter((player) => player.slot === null);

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
            <header className="page-header">
                <span className="brand">PlayerScanner</span>
                <div className="header-actions">
                    <button type="button" className="button-quiet" onClick={onBack}>Retour</button>
                    {accountMenu}
                </div>
            </header>

            <main className="match">
                <div className="match-info">
                    <h1 className="match-title">{match.homeTeam.name} – {match.awayTeam.name}</h1>
                    <p>
                        {new Date(match.matchDate).toLocaleString("fr-BE", { dateStyle: "long", timeStyle: "short" })}
                        {" · "}
                        {statusLabels[match.status]}
                    </p>

                    <div className="match-sides" role="group" aria-label="Équipe affichée">
                        <button type="button" aria-pressed={side === "home"} onClick={() => setSide("home")}>
                            {match.homeTeam.name}
                        </button>
                        <button type="button" aria-pressed={side === "away"} onClick={() => setSide("away")}>
                            {match.awayTeam.name}
                        </button>
                    </div>

                    {team.ghost ? (
                        <p>Cette équipe n'utilise pas PlayerScanner : sa composition n'est pas renseignée.</p>
                    ) : (
                        <p className="match-count">Titulaires placés : {placedPlayers.length} sur 11 (4-4-2)</p>
                    )}
                    {canEdit && <p>Clique sur un rond pour placer un joueur.</p>}
                    {otherPlayers.length > 0 && (
                        <p>
                            Dans le groupe, sans place sur le terrain :{" "}
                            {otherPlayers.map((player) => `${player.firstName} ${player.lastName}`).join(", ")}
                        </p>
                    )}
                    {error && <p className="message-error" role="alert">{error}</p>}
                </div>

                <Pitch players={placedPlayers} canEdit={canEdit} onSlotClick={setSelectedSlot} />
            </main>

            {selectedSlot !== null && (
                <PlayerPicker
                    teamId={team.id}
                    placedPlayers={placedPlayers}
                    currentPlayer={placedPlayers.find((player) => player.slot === selectedSlot)}
                    onPick={(playerId) => updateSlot(playerId)}
                    onRemove={() => updateSlot(null)}
                    onClose={() => setSelectedSlot(null)}
                />
            )}
        </div>
    );
}

export default MatchPage;
