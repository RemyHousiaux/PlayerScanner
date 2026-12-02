package org.example.repository;

import org.example.model.Club;
import org.example.model.Match;
import org.example.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    @Query("select teams from Team teams where teams.club.id = :clubId")
    List<Team> findTeamsByClubId(@Param("clubId") Long clubId);

    @Query("select match from Match match where match.homeTeam.id = :teamId or match.awayTeam.id =: teamId")
    List<Match> findMatchesForTeam(@Param("teamId")Long teamId);

}