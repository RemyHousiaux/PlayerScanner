package org.example.repository;

import org.example.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {
    // lower() des deux côtés : "rfc bioul" trouve "RFC Bioul"
    @Query("select club from Club club where lower(club.name) = lower(:clubName)")
    Optional<Club> findClubByName(@Param("clubName") String clubName);

    boolean existsByNameIgnoreCase(String name);

    // Les 10 premiers clubs dont le nom contient ce texte, par ordre alphabétique
    List<Club> findTop10ByNameContainingIgnoreCaseOrderByName(String text);

}