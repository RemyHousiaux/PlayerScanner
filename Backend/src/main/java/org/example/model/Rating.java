package org.example.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "evaluator_id", nullable = false)
    private User evaluator;

    @Column(name = "rating_value", precision = 3, scale = 1)
    private BigDecimal ratingValue;

    @Column(name = "is_coach_evaluation", nullable = false)
    private Boolean isCoachEvaluation;

    @Column(name = "created_at")
    private Instant createdAt;


    public Rating() {}

    public Rating(Player player, Match match, User evaluator, BigDecimal ratingValue, Boolean isCoachEvaluation) {
        this.player = player;
        this.match = match;
        this.evaluator = evaluator;
        this.ratingValue = ratingValue;
        this.isCoachEvaluation = isCoachEvaluation;
    }

    // Automatisation de la date et des valeurs par défaut
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.isCoachEvaluation == null) {
            this.isCoachEvaluation = false;
        }
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Match getMatch() {
        return match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

    public User getEvaluator() {
        return evaluator;
    }

    public void setEvaluator(User evaluator) {
        this.evaluator = evaluator;
    }

    public BigDecimal getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(BigDecimal ratingValue) {
        this.ratingValue = ratingValue;
    }

    public Boolean getIsCoachEvaluation() {
        return isCoachEvaluation;
    }

    public void setIsCoachEvaluation(Boolean isCoachEvaluation) {
        this.isCoachEvaluation = isCoachEvaluation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

}