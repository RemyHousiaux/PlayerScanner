package org.example.repository;

import org.example.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    @Query("select match from Match match where match.homeTeam.id = :teamId or match.awayTeam.id =: teamId")
    List<Match> findMatchesForTeam(@Param("teamId")Long teamId);

}