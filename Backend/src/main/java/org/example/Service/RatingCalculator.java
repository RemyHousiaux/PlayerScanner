package org.example.Service;

import org.example.model.PlayerStat;

import java.math.BigDecimal;
import java.util.List;

public class RatingCalculator {
    private static final BigDecimal START = new BigDecimal("6");
    private static final BigDecimal MIN = BigDecimal.ZERO;
    private static final BigDecimal MAX = BigDecimal.TEN;

    public static BigDecimal calculate(List<PlayerStat> stats){
        BigDecimal rating = START;
        for (PlayerStat stat : stats){
            rating = rating.add(stat.getPointsImpact());
        }
        return rating.max(MIN).min(MAX);
    }

}
