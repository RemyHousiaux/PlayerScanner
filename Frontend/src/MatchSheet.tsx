import "./MatchSheet.css";
import type { Match, PlayerInMatch, Team } from "./types";

type MatchSheetProps = {
  match: Match;
};

type TeamSideProps = {
  team: Team;
  players: PlayerInMatch[];
  side: "away" | "home";
};

function playerName(player: PlayerInMatch): string {
  return `${player.firstName} ${player.lastName}`;
}

function getInitials(teamName: string): string {
  return teamName
    .split(/\s+/)
    .slice(0, 2)
    .map((word) => word[0])
    .join("")
    .toUpperCase();
}

function formationRows(players: PlayerInMatch[]): PlayerInMatch[][] {
  const rowSizes = [1, 4, 4, 2];
  const rows: PlayerInMatch[][] = [];
  let playerIndex = 0;

  for (const rowSize of rowSizes) {
    const row = players.slice(playerIndex, playerIndex + rowSize);
    if (row.length > 0) rows.push(row);
    playerIndex += rowSize;
  }

  while (playerIndex < players.length) {
    const row = players.slice(playerIndex, playerIndex + 4);
    rows.push(row);
    playerIndex += row.length;
  }

  return rows;
}

function TeamBar({ team, playerCount }: { team: Team; playerCount: number }) {
  return (
    <header className="team-bar">
      <span className="team-crest" aria-hidden="true">
        {getInitials(team.name)}
      </span>
      <h2 className="team-bar__name">{team.name}</h2>
      <span className="team-bar__count">
        {playerCount} {playerCount === 1 ? "starter" : "starters"}
      </span>
    </header>
  );
}

function TeamSide({ team, players, side }: TeamSideProps) {
  const rows = formationRows(players);

  return (
    <div className={`pitch-half pitch-half--${side}`}>
      {rows.length === 0 ? (
        <p className="empty-lineup">No starters selected</p>
      ) : (
        rows.map((row, rowIndex) => (
          <div className="player-row" key={`${side}-row-${rowIndex}`}>
            {row.map((player) => (
              <div className="player-marker" key={player.playerId}>
                <span className="player-avatar" aria-hidden="true">
                  {player.firstName[0]}
                  {player.lastName[0]}
                </span>
                <span className="player-marker__name">{playerName(player)}</span>
              </div>
            ))}
          </div>
        ))
      )}
    </div>
  );
}

function MatchSheet({ match }: MatchSheetProps) {
  const players = match.players ?? [];
  const homePlayers = players.filter(
    (player) => player.teamId === match.homeTeam.id,
  );
  const awayPlayers = players.filter(
    (player) => player.teamId === match.awayTeam.id,
  );
  const homeStarters = homePlayers.filter((player) => player.role === "TITULAIRE");
  const awayStarters = awayPlayers.filter((player) => player.role === "TITULAIRE");
  const homeSubstitutes = homePlayers.filter(
    (player) => player.role === "REMPLACANT",
  );
  const awaySubstitutes = awayPlayers.filter(
    (player) => player.role === "REMPLACANT",
  );

  return (
    <main className="match-sheet">
      <TeamBar team={match.awayTeam} playerCount={awayStarters.length} />

      <section
        className="football-pitch"
        aria-label={`${match.awayTeam.name} versus ${match.homeTeam.name} lineup`}
      >
        <div className="pitch-markings" aria-hidden="true">
          <div className="penalty-box penalty-box--top" />
          <div className="goal-box goal-box--top" />
          <div className="center-circle" />
          <div className="penalty-box penalty-box--bottom" />
          <div className="goal-box goal-box--bottom" />
        </div>
        <TeamSide team={match.awayTeam} players={awayStarters} side="away" />
        <TeamSide team={match.homeTeam} players={homeStarters} side="home" />
      </section>

      {(awaySubstitutes.length > 0 || homeSubstitutes.length > 0) && (
        <section className="substitutes" aria-label="Substitutes">
          {awaySubstitutes.length > 0 && (
            <p>
              <strong>{match.awayTeam.name} substitutes:</strong>{" "}
              {awaySubstitutes.map(playerName).join(", ")}
            </p>
          )}
          {homeSubstitutes.length > 0 && (
            <p>
              <strong>{match.homeTeam.name} substitutes:</strong>{" "}
              {homeSubstitutes.map(playerName).join(", ")}
            </p>
          )}
        </section>
      )}

      <TeamBar team={match.homeTeam} playerCount={homeStarters.length} />
      <p className="match-meta">
        {match.matchDate.replace("T", " ")} <span aria-hidden="true">·</span>{" "}
        {match.status}
      </p>
    </main>
  );
}

export default MatchSheet;
