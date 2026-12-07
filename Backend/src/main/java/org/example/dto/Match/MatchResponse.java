package org.example.dto.Match;

import org.example.Enums.MatchStatus;
import org.example.dto.Team.TeamName;

import java.time.LocalDateTime;
import java.util.List;

public record MatchResponse(
        Long id,
        TeamName homeTeam,
        TeamName awayTeam,
        List<PlayerInMatch> players,
        LocalDateTime matchDate,
        MatchStatus status
) {
}
