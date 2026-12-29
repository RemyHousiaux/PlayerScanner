package org.example.dto.Match;

import org.example.Enums.MatchStatus;

import java.time.LocalDateTime;
import java.util.List;

public record MatchResponse(
        Long id,
        MatchTeam homeTeam,
        MatchTeam awayTeam,
        int homeScore,
        int awayScore,
        List<PlayerInMatch> players,
        LocalDateTime matchDate,
        MatchStatus status
) {
}
