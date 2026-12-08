package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;

public record PlacePlayerRequest(@NotNull Long playerId) {
}
