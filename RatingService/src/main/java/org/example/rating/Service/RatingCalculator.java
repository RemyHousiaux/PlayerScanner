package org.example.rating.Service;

import java.math.BigDecimal;
import java.util.List;

public class RatingCalculator {
    private static final BigDecimal START = new BigDecimal("6");
    private static final BigDecimal MIN = BigDecimal.ZERO;
    private static final BigDecimal MAX = BigDecimal.TEN;

    // La note d'un joueur : 6 au départ, plus les points de chaque action, toujours entre 0 et 10
    public static BigDecimal calculate(List<BigDecimal> points) {
        BigDecimal rating = START;
        for (BigDecimal point : points) {
            rating = rating.add(point);
        }
        return rating.max(MIN).min(MAX);
    }
}
