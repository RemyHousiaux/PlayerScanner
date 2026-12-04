package org.example.dto.Match;

import org.example.Enums.MatchPlayerRole;

public record UpdatePlayerRoleResponse(
        Long matchId,
        Long playerId,
        MatchPlayerRole role
) {}
