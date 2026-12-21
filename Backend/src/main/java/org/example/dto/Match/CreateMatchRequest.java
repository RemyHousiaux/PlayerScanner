package org.example.dto.Match;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

// Le match vu par le coach qui le crée :
// - teamId : son équipe ; atHome : vrai s'il joue à domicile
// - l'adversaire, donné d'une seule des deux façons :
//     opponentTeamId : une équipe qui existe dans PlayerScanner
//     opponentName : le nom d'un adversaire hors PlayerScanner (une équipe fantôme sera créée)
public record CreateMatchRequest(
        @NotNull Long teamId,
        @NotNull Boolean atHome,
        Long opponentTeamId,
        @Size(max = 100) String opponentName,
        @NotNull LocalDateTime matchDate
) {
}
