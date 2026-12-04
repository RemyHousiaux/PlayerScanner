package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateMatchRequest(
        @NotNull Long homeTeamId,
        @NotNull Long awayTeamId,
        @NotNull LocalDateTime matchDate
) {
}
