package org.example.dto.Team;

import org.example.Enums.MatchStatus;

import java.time.LocalDateTime;

public record TeamMatch(Long id, String homeTeamName, String awayTeamName, LocalDateTime matchDate, MatchStatus status) {
}
