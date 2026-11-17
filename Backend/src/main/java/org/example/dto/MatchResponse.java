package org.example.dto;

import org.antlr.v4.runtime.misc.NotNull;
import org.example.Enums.MatchStatus;
import org.example.Enums.MatchPlayerRole;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.example.model.Player;
import org.example.model.Team;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public record MatchResponse(
        Long id,
        TeamSummary homeTeam,
        TeamSummary awayTeam,
        List<PlayerInMatch> players,
        Instant createdAt,
        LocalDateTime matchDate,
        String qrCodeToken,
        MatchStatus status
) {
    public static MatchResponse from(Match match, List<MatchPlayer> matchPlayers) {
        return new MatchResponse(
                match.getId(),
                TeamSummary.from(match.getHomeTeam()),
                TeamSummary.from(match.getAwayTeam()),
                matchPlayers.stream().map(PlayerInMatch::from).toList(),
                match.getCreatedAt(),
                match.getMatchDate(),
                match.getQrCodeToken(),
                match.getStatus()
        );
    }

    public record PlayerInMatch(Long playerId,Long teamId, String firstName, String lastName, MatchPlayerRole role) {
        private static PlayerInMatch from(MatchPlayer matchPlayer) {
            Player player = matchPlayer.getPlayer();
            return new PlayerInMatch(
                    player.getId(),
                    matchPlayer.getPlayer().getTeam().getId(),
                    player.getFirstName(),
                    player.getLastName(),
                    matchPlayer.getRole()
            );
        }
    }

    public record TeamSummary(Long id, String name, String club) {
        private static TeamSummary from(Team team) {
            return new TeamSummary(team.getId(), team.getName(), team.getClub().getName());
        }

    }

}
