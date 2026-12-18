package org.example.dto.Team;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Pas de champ "coach" : le coach est toujours celui qui crée l'équipe
public record CreateTeamRequest(@NotBlank @Size(max = 100) String name) {
}
