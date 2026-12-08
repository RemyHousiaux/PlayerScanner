package org.example.repository;

import org.example.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player,Long> {

    @Query("select player from Player player where player.team.id = :teamId order by player.lastName, player.firstName")
    List<Player> findPlayersByTeamId(@Param("teamId") Long teamId);
}
