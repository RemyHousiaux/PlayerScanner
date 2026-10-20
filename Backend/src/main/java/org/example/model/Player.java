package org.example.model;

import jakarta.persistence.*;
import org.example.Enums.PositionOnField;

import java.time.Instant;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_position", length = 50)
    private PositionOnField preferredPosition;

    @Column(name = "created_at")
    private Instant createdAt;

    public Player() {}

    public Player(Team team, String firstName, String lastName, PositionOnField preferredPosition, Instant createdAt) {
        this.team = team;
        this.firstName = firstName;
        this.lastName = lastName;
        this.preferredPosition = preferredPosition;
        this.createdAt = createdAt;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public PositionOnField getPreferredPosition() {
        return preferredPosition;
    }

    public void setPreferredPosition(PositionOnField preferredPosition) {
        this.preferredPosition = preferredPosition;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}