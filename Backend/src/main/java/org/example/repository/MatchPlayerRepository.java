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
    @Query("select matchPlayer from MatchPlayer matchPlayer" +
            " join fetch matchPlayer.player player" +
            " join fetch player.team where matchPlayer.match.id = :matchId")

    List<MatchPlayer> findMatchLineUpByMatchId(@Param("matchId")Long matchId);

    @Query("""
    select matchPlayer
    from MatchPlayer matchPlayer
    join fetch matchPlayer.player
    where matchPlayer.match.id = :matchId
      and matchPlayer.player.id = :playerId
    """)
    Optional<MatchPlayer> findMatchPlayer(
            @Param("matchId") Long matchId,
            @Param("playerId") Long playerId
    );
}