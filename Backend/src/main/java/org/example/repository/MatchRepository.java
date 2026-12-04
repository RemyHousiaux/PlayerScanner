package org.example.repository;

import org.example.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    @Query("""
    select match
    from Match match
    join fetch match.homeTeam
    join fetch match.awayTeam
    where match.id = :matchId
    """)
    Optional<Match> findMatchWithTeamsById(@Param("matchId") Long matchId);

    @Query("select match from Match match where match.homeTeam.id = :teamId or match.awayTeam.id = :teamId")
    List<Match> findMatchesForTeam(@Param("teamId")Long teamId);

}