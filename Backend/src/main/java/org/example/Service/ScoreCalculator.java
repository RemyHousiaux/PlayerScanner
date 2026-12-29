package org.example.Service;

import org.example.Enums.ActionType;
import org.example.model.PlayerStat;
import org.example.model.Team;

import java.util.List;

public class ScoreCalculator {

    // Le nombre de buts d'une équipe. On appelle la méthode deux fois : une fois par équipe.
    public static int countGoals(Team team, List<PlayerStat> matchStats) {
        int goals = 0;
        for (PlayerStat stat : matchStats) {
            if (team.isGhost()) {
                // Un fantôme n'a pas de joueurs : ses buts sont les goals concédés par notre gardien
                if (stat.getActionType() == ActionType.GOAL_CONCEDE) {
                    goals++;
                }
            } else {
                // Une vraie équipe : on compte les buts de ses joueurs
                boolean playsForTeam = stat.getPlayer().getTeam().getId().equals(team.getId());
                if (playsForTeam && stat.getActionType() == ActionType.BUT) {
                    goals++;
                }
            }
        }
        return goals;
    }
}

