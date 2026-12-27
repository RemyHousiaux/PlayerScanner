package org.example.dto.Match;

import org.example.Enums.MatchPlayerRole;

import java.math.BigDecimal;
import java.util.List;

public record PlayerInMatch(Long playerId,
                            Long teamId,
                            String firstName,
                            String lastName,
                            MatchPlayerRole role,
                            Integer slot,
                            BigDecimal rating,
                            List<PlayerAction> actions) {
}
