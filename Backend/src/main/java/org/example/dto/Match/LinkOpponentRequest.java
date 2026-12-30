package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;

public record LinkOpponentRequest(@NotNull Long teamId) {
}
