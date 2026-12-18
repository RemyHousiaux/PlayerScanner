package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// L'adversaire est donné d'une seule des deux façons :
// - awayTeamId : une équipe qui existe dans PlayerScanner
// - opponentName : le nom d'un adversaire hors PlayerScanner (une équipe fantôme sera créée)
public record CreateMatchRequest(
        @NotNull Long homeTeamId,
        Long awayTeamId,
        @Size(max = 100) String opponentName,
        @NotNull LocalDateTime matchDate
) {
}
