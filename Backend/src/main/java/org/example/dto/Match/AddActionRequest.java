package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;
import org.example.Enums.ActionType;

public record AddActionRequest(@NotNull ActionType actionType) {
}
