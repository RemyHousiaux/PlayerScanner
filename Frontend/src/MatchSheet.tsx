import "./MatchSheet.css";
import type { Match, PlayerInMatch } from "./types";

function MatchSheet({ match } : {match: Match}) {
    const players = match.players ?? [];

    function playerName(player: PlayerInMatch) :string{
        return `${player.firstName} ${player.lastName}`;
    } {

    const homePlayers = players.filter(
        (player) => player.teamId === match.homeTeam.id
    );
    const awayPlayers = players.filter(
        (player) => player.teamId === match.awayTeam.id
    );

    return (
        <main className="match-sheet">
            {<header className="match-header">
                <h1>{match.homeTeam.name} vs {match.awayTeam.name}</h1>
                <p>{match.matchDate} · {match.status}</p>
            </header>
            }

            <section className="team-columns">
                <TeamColumn name={match.homeTeam.name} players={homePlayers} />
                <TeamColumn name={match.awayTeam.name} players={awayPlayers} />
            </section>
        </main>
    );
}

function TeamColumn({ name, players}:
                    {name: string;
                     players: PlayerInMatch[]}) {
    const starters = players.filter((player) => player.role === "TITULAIRE");
    const substitutes = players.filter((player) => player.role === "REMPLACANT");

        return (
            <section className="team-column">
                <h2>{name}</h2>

                <h3>Starters</h3>
                {starters.map((player) => (
                    <p key={player.playerId}>{playerName(player)}</p>
                ))}

                <h3>Substitutes</h3>
                {substitutes.map((player) => (
                    <p key={player.playerId}>{playerName(player)}</p>
                ))}
            </section>
        );
    }
}

export default MatchSheet;