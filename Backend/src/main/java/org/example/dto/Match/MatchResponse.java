package org.example.dto.Match;

import org.example.Enums.MatchStatus;

import java.time.LocalDateTime;
import java.util.List;

public record MatchResponse(Long id, Long homeTeamId, String homeTeamName,Long awayTeamId, String awayTeamName, List<PlayerInMatch> players, LocalDateTime matchDate, MatchStatus status ) {

}
