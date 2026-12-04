package org.example.dto.Match;

import org.example.Enums.MatchStatus;

import java.time.Instant;
import java.time.LocalDateTime;

public record CreateMatchResponse(Long id,Long homeTeamId,String homeTeamName,Long awayTeamId,String awayTeamName,Instant createdAt,LocalDateTime matchDate,MatchStatus status) {
}
