package org.example.repository;

import org.example.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {
    @Query("select club from Club club where club.name = :clubName")
    Optional<Club> findClubByName(@Param("clubName") String clubName);


}