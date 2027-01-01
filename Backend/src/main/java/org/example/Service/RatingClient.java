package org.example.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Demande les notes des joueurs au service de notes (RatingService), qui tourne à part
@Component
public class RatingClient {
    private static final Logger log = LoggerFactory.getLogger(RatingClient.class);

    private final RestClient restClient;

    public RatingClient(RestClient.Builder builder, @Value("${app.rating-service.url}") String url) {
        // Sans limite de temps, un service de notes bloqué bloquerait aussi la page du match
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(1000); // en millisecondes
        requestFactory.setReadTimeout(2000);
        this.restClient = builder.baseUrl(url).requestFactory(requestFactory).build();
    }

    // Envoie les points de chaque joueur, reçoit la note de chacun (la clé est l'id du joueur).
    // Si le service ne répond pas, on renvoie une Map vide : le match s'affiche alors sans les notes.
    public Map<Long, BigDecimal> getRatings(Map<Long, List<BigDecimal>> pointsByPlayer) {
        try {
            return restClient.post()
                    .uri("/api/ratings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(pointsByPlayer)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<Long, BigDecimal>>() {});
        } catch (RestClientException e) {
            log.warn("Le service de notes ne répond pas : {}", e.getMessage());
            return Map.of();
        }
    }
}
