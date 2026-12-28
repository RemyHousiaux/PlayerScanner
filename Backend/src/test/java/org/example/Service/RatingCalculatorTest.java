package org.example.Service;

import org.example.Enums.ActionType;
import org.example.model.PlayerStat;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RatingCalculatorTest {

    //Une action, avec les points de son barème
    private PlayerStat stat(ActionType actionType) {
        PlayerStat stat = new PlayerStat();
        stat.setPointsImpact(actionType.getPoints());
        return stat;
    }

    @Test
    void calculate_TwoGoalsAndYellowCard_returnSevenAndAHalf(){
        List<PlayerStat> stats = List.of(stat(ActionType.BUT), stat(ActionType.BUT), stat(ActionType.CARTON_JAUNE));
        assertEquals(new BigDecimal("7.5"), RatingCalculator.calculate(stats));
    }

    @Test
    void calculate_noAction_returnsSix(){
        List<PlayerStat> stats = List.of();
        assertEquals(new BigDecimal("6"), RatingCalculator.calculate(stats));
    }

    @Test
    void calculate_redCard_returnsZero(){
        List<PlayerStat> stats = List.of(stat(ActionType.CARTON_ROUGE));
        assertEquals(new BigDecimal("0"), RatingCalculator.calculate(stats));
    }

    @Test
    void calculate_fiveGoals_returnsTen(){
        List<PlayerStat> stats = List.of(stat(ActionType.BUT),stat(ActionType.BUT),stat(ActionType.BUT),stat(ActionType.BUT),stat(ActionType.BUT));
        assertEquals(new BigDecimal("10"), RatingCalculator.calculate(stats));
    }
}
