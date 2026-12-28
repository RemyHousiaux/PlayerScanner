package org.example.repository;

import org.example.model.PlayerStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerStatRepository extends JpaRepository<PlayerStat, Long> {
    List<PlayerStat> findByMatchIdOrderById(Long matchId);
}
