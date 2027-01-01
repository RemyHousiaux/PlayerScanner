package org.example.rating.Service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RatingCalculatorTest {

    private static final BigDecimal GOAL = new BigDecimal("1");
    private static final BigDecimal YELLOW_CARD = new BigDecimal("-0.5");
    private static final BigDecimal RED_CARD = new BigDecimal("-10");

    @Test
    void calculate_noAction_returnsSix() {
        assertEquals(new BigDecimal("6"), RatingCalculator.calculate(List.of()));
    }

    @Test
    void calculate_twoGoalsAndYellowCard_returnsSevenAndAHalf() {
        assertEquals(new BigDecimal("7.5"), RatingCalculator.calculate(List.of(GOAL, GOAL, YELLOW_CARD)));
    }

    @Test
    void calculate_redCard_neverGoesBelowZero() {
        assertEquals(new BigDecimal("0"), RatingCalculator.calculate(List.of(RED_CARD)));
    }

    @Test
    void calculate_fiveGoals_neverGoesAboveTen() {
        assertEquals(new BigDecimal("10"), RatingCalculator.calculate(List.of(GOAL, GOAL, GOAL, GOAL, GOAL)));
    }
}
