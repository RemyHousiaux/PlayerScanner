package org.example.Service;

import org.example.Enums.ActionType;
import org.example.model.Club;
import org.example.model.Player;
import org.example.model.PlayerStat;
import org.example.model.Team;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreCalculatorTest {
    private final Team teamA = team(1L);
    private final Team teamB = team(2L);
    private final Team ghost = Team.ghost("Adversaire");

    // Une vraie équipe : elle a un club, contrairement à un fantôme
    private static Team team(Long id) {
        Team team = new Team();
        team.setId(id);
        team.setClub(new Club());
        return team;
    }


    // Une action d'un joueur de cette équipe
    private static PlayerStat stat(Team team, ActionType actionType) {
        Player player = new Player();
        player.setTeam(team);
        PlayerStat stat = new PlayerStat();
        stat.setPlayer(player);
        stat.setActionType(actionType);
        return stat;
    }

    @Test
    void noAction_isZero() {
        assertEquals(0, ScoreCalculator.countGoals(teamA, List.of()));
    }

    @Test
    void twoRealTeams_countTheGoalsOfTheirOwnPlayers() {
        List<PlayerStat> stats = List.of(stat(teamA, ActionType.BUT), stat(teamB, ActionType.BUT), stat(teamA, ActionType.BUT));

        assertEquals(2, ScoreCalculator.countGoals(teamA, stats));
        assertEquals(1, ScoreCalculator.countGoals(teamB, stats));
    }

    @Test
    void twoRealTeams_concededGoalDoesNotChangeTheScore() {
        List<PlayerStat> stats = List.of(stat(teamA, ActionType.BUT), stat(teamB, ActionType.GOAL_CONCEDE));

        assertEquals(1, ScoreCalculator.countGoals(teamA, stats));
        assertEquals(0, ScoreCalculator.countGoals(teamB, stats));
    }

    @Test
    void ghostOpponent_scoresTheGoalsWeConcede() {
        List<PlayerStat> stats = List.of(stat(teamA, ActionType.BUT), stat(teamA, ActionType.BUT), stat(teamA, ActionType.GOAL_CONCEDE));

        assertEquals(2, ScoreCalculator.countGoals(teamA, stats));
        assertEquals(1, ScoreCalculator.countGoals(ghost, stats));
    }

    @Test
    void otherActionsDoNotCount() {
        List<PlayerStat> stats = List.of(stat(teamA, ActionType.PASSE_DECISIVE), stat(teamA, ActionType.ARRET));

        assertEquals(0, ScoreCalculator.countGoals(teamA, stats));
        assertEquals(0, ScoreCalculator.countGoals(ghost, stats));
    }


}
