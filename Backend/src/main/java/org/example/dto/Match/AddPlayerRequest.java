package org.example.dto.Match;


import jakarta.validation.constraints.NotNull;
import org.example.Enums.MatchPlayerRole;

public class AddPlayerRequest {
    @NotNull
    public Long playerId;
    @NotNull
    public MatchPlayerRole role;
}
