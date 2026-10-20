package org.example.model;

import jakarta.persistence.*;
import org.example.Enums.PositionOnField;

@Entity
@Table(name = "match_players")
public class MatchPlayer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id",nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id",nullable = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_in_match",length = 50)
    private PositionOnField role;

    public MatchPlayer() {}

    public MatchPlayer(Match match, Player player, PositionOnField role) {
        this.match = match;
        this.player = player;
        this.role = role;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Match getMatch() {
        return match;
    }
    public void setMatch(Match match) {
        this.match = match;
    }

    public Player getPlayer() {
        return player;
    }
    public void setPlayer(Player player) {
        this.player = player;
    }

    public PositionOnField getRole() {
        return role;
    }
    public void setRole(PositionOnField role) {
        this.role = role;
    }
}
