package org.example.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams",
        uniqueConstraints = @UniqueConstraint(columnNames = {"club_id", "name"}))
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    // null pour une équipe fantôme (adversaire hors PlayerScanner)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    private Club club;


    // null si personne n'entraîne l'équipe dans PlayerScanner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coach_id")
    private User coach;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Player> players = new ArrayList<>();

    @Column(name = "created_at")
    private Instant createdAt;

    public Team() {}

    public Team(String name, Club club, User coach) {
        this.name = name;
        this.club = club;
        this.coach = coach;
    }

    // Un adversaire qui n'utilise pas PlayerScanner : seulement un nom, sans club ni coach
    public static Team ghost(String name) {
        return new Team(name, null, null);
    }

    public boolean isGhost() {
        return club == null;
    }

    public boolean isCoachedBy(Long userId) {
        return coach != null && coach.getId().equals(userId);
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = Instant.now();
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Club getClub() { return club; }
    public void setClub(Club club) { this.club = club; }

    public User getCoach() { return coach; }
    public void setCoach(User coach) { this.coach = coach; }

    public List<Player> getPlayers() { return players; }
    public void setPlayers(List<Player> players) { this.players = players; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}