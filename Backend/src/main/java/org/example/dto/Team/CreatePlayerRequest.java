package org.example.dto.Team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.example.Enums.PositionOnField;

public record CreatePlayerRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        PositionOnField position
) {
}
