package org.example.model;

import jakarta.persistence.*;
import org.example.Enums.MatchPlayerRole;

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
    @Column(name = "role_in_match",length = 50, nullable = false)
    private MatchPlayerRole role;

    // Rond occupé sur le terrain (1 à 11), null si le joueur n'est pas placé
    @Column(name = "lineup_slot")
    private Integer slot;

    public MatchPlayer() {}

    public MatchPlayer(Match match, Player player, MatchPlayerRole role) {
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

    public Integer getSlot() {
        return slot;
    }
    public void setSlot(Integer slot) {
        this.slot = slot;
    }

    public MatchPlayerRole getRole() {
        return role;
    }
    public void setRole(MatchPlayerRole role) {
        this.role = role;
    }

    // Le rond 1 est toujours celui du gardien (voir la formation dans Pitch.tsx)
    public boolean isGoalkeeper() {
        return slot != null && slot == 1;
    }

}
