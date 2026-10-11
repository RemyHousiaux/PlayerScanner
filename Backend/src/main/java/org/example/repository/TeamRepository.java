package org.example.repository;

import org.example.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    // Toutes les équipes d'un coach (utile pour "mes équipes" après connexion)
    List<Team> findByCoachId(Long coachId);

    // Toutes les équipes d'un club (ex. "Bioul" → Réserve Bioul, P2 Bioul, ...)
    List<Team> findByClubId(Long clubId);

    // Vérifier l'unicité (club_id, name) — cf. ta contrainte UNIQUE en V2
    Optional<Team> findByClubIdAndName(Long clubId, String name);
    boolean existsByClubIdAndName(Long clubId, String name);
}