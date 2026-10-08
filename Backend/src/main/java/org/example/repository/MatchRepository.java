package org.example.repository;

import org.example.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Player,Long> {
}
