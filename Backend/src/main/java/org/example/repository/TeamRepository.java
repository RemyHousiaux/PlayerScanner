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

    @Query("select team.id from Team team where team.coach.id = :coachId")
    List<Long> findIdsByCoachId(@Param("coachId") Long coachId);

    // "ClubId" : Spring Data comprend team.club.id
    boolean existsByClubIdAndNameIgnoreCase(Long clubId, String name);

    boolean existsByClubId(Long clubId);

}