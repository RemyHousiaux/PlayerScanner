package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;
import org.example.Enums.MatchPlayerRole;

public class UpdatePlayerRoleRequest {
    @NotNull
    public MatchPlayerRole role;
}