import { useEffect, useRef, useState, type SubmitEvent } from "react";
import { fetchClubTeams, searchClub } from "./api";
import type { Team } from "./types";

type OpponentPickerProps = {
    myTeamId: number;
    ghostName: string; // le nom tapé à la création du match
    error: string;
    sending: boolean;
    onPick: (teamId: number) => void;
    onClose: () => void;
};

// Fenêtre pour remplacer l'adversaire fantôme par une vraie équipe
function OpponentPicker({ myTeamId, ghostName, error, sending, onPick, onClose }: OpponentPickerProps) {
    const dialogRef = useRef<HTMLDialogElement>(null);
    const [clubName, setClubName] = useState(ghostName);
    const [teams, setTeams] = useState<Team[] | null>(null); // null = pas encore cherché
    const [searching, setSearching] = useState(false);
    const [searchError, setSearchError] = useState("");

    useEffect(() => {
        dialogRef.current?.showModal();
    }, []);

    // 1) Cherche le club, puis 2) charge ses équipes
    async function handleSearch(event: SubmitEvent<HTMLFormElement>) {
        event.preventDefault(); // empêche le navigateur de recharger la page
        const name = clubName.trim();
        if (name === "") return;

        setSearchError("");
        setTeams(null);
        setSearching(true);
        try {
            const club = await searchClub(name);
            if (club === null) {
                setSearchError(`Aucun club « ${name} » sur PlayerScanner. Vérifie l'orthographe.`);
                return;
            }
            const clubTeams = await fetchClubTeams(club.id);
            setTeams(clubTeams.filter((team) => team.id !== myTeamId)); // on ne joue pas contre soi-même
        } catch {
            setSearchError("Le serveur ne répond pas. Réessaie dans un instant.");
        } finally {
            setSearching(false);
        }
    }

    return (
        <dialog ref={dialogRef} className="picker" aria-labelledby="opponent-title" onClose={onClose}>
            <h2 id="opponent-title">Relier « {ghostName} » à une vraie équipe</h2>

            <form className="opponent-search" onSubmit={handleSearch}>
                <input aria-label="Club adverse" value={clubName} onChange={(event) => setClubName(event.target.value)} />
                <button type="submit" className="button-quiet" disabled={searching}>
                    {searching ? "Recherche…" : "Chercher"}
                </button>
            </form>

            {searchError && <p className="message-error" role="alert">{searchError}</p>}
            {error && <p className="message-error" role="alert">{error}</p>}
            {teams?.length === 0 && <p>Ce club n'a pas d'équipe disponible.</p>}

            <ul className="picker-list">
                {teams?.map((team) => (
                    <li key={team.id}>
                        <button type="button" disabled={sending} onClick={() => onPick(team.id)}>{team.name}</button>
                    </li>
                ))}
            </ul>

            <div className="picker-actions">
                <button type="button" className="button-quiet" onClick={onClose}>Annuler</button>
            </div>
        </dialog>
    );
}

export default OpponentPicker;
