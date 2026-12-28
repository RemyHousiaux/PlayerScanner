package org.example.model;

import jakarta.persistence.*;
import org.example.Enums.ActionType;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.math.BigDecimal;


import java.time.Instant;

@Entity
@Table(name = "player_stats")
public class PlayerStat {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "submitted_by_user_id")
    private User submittedByUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", length = 50,nullable = false)
    private ActionType actionType;

    @Column(name = "points_impact", nullable = false, precision = 4, scale = 2)
    private BigDecimal pointsImpact;

    @Column(name = "minute_in_match")
    private Integer minuteInMatch;

    @ColumnDefault("false")
    @Column(name = "is_validated")
    private Boolean isValidated;

    @Column(name = "created_at")
    private Instant createdAt;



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

    public User getSubmittedByUser() {
        return submittedByUser;
    }

    public void setSubmittedByUser(User submittedByUser) {
        this.submittedByUser = submittedByUser;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {this.actionType = actionType;}

    public BigDecimal getPointsImpact() {
        return pointsImpact;
    }

    public void setPointsImpact(BigDecimal pointsImpact) {
        this.pointsImpact = pointsImpact;
    }

    public Integer getMinuteInMatch() {
        return minuteInMatch;
    }

    public void setMinuteInMatch(Integer minuteInMatch) {
        this.minuteInMatch = minuteInMatch;
    }

    public Boolean getIsValidated() {
        return isValidated;
    }

    public void setIsValidated(Boolean isValidated) {
        this.isValidated = isValidated;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

}