package org.example.dto;

import org.example.Enums.MatchPlayerRole;

public record AddPlayerToMatchResponse(
        Long matchId,
        Long playerId,
        String firstName,
        String lastName,
        String teamName,
        MatchPlayerRole role
) {}