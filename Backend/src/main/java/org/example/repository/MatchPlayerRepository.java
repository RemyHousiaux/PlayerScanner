package org.example.repository;

import org.example.model.MatchPlayer;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchPlayerRepository extends JpaRepository<MatchPlayer, Long> {
    @Query("select mp from MatchPlayer mp join fetch mp.player where mp.match.id = :matchId")
    List<MatchPlayer> findAllWithPlayerByMatchId(@Param("matchId") Long matchId);

    Optional<MatchPlayer> findByMatch_IdAndPlayer_Id(Long matchId, Long playerId);
}