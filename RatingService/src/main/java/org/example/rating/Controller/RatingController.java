package org.example.rating.Controller;

import org.example.rating.Service.RatingCalculator;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    // Reçoit les points de chaque joueur du match, renvoie la note de chacun.
    // Un seul appel pour tout le match : la clé est l'id du joueur.
    @PostMapping
    public Map<Long, BigDecimal> calculateRatings(@RequestBody Map<Long, List<BigDecimal>> pointsByPlayer) {
        Map<Long, BigDecimal> ratings = new HashMap<>();
        for (Map.Entry<Long, List<BigDecimal>> entry : pointsByPlayer.entrySet()) {
            ratings.put(entry.getKey(), RatingCalculator.calculate(entry.getValue()));
        }
        return ratings;
    }
}
