package org.example.dto.Match;

import org.example.Enums.MatchPlayerRole;

public record PlayerInMatch(Long playerId, Long teamId, String firstName, String lastName, MatchPlayerRole role, Integer slot) {
}
