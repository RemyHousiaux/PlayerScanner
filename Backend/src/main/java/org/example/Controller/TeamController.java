package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Service.AppUserDetails;
import org.example.Service.TeamService;
import org.example.dto.Team.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/clubs")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService){
        this.teamService = teamService;
    }


    @GetMapping("/{clubId}/teams")
    public ResponseEntity<List<TeamName>> getListOfTeams(@PathVariable Long clubId){
        return ResponseEntity.ok(teamService.getTeamList(clubId));
    }

    @PostMapping("/{clubId}/teams")
    public ResponseEntity<TeamName> createTeam(@PathVariable Long clubId, @Valid @RequestBody CreateTeamRequest request, @AuthenticationPrincipal AppUserDetails user){
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.createTeam(clubId, request, user.getId()));
    }

    @GetMapping("/team/{teamId}/matches")
    public ResponseEntity<List<TeamMatch>> getListOfMatches( @PathVariable Long teamId){
        return ResponseEntity.ok(teamService.getTeamMatches(teamId));
    }

    @GetMapping("/team/{teamId}")
    public ResponseEntity<TeamDetails> getTeam(@PathVariable Long teamId){
        return ResponseEntity.ok(teamService.getTeamById(teamId));
    }

    @GetMapping("/team/{teamId}/players")
    public ResponseEntity<List<TeamPlayer>> getListOfPlayers(@PathVariable Long teamId){
        return ResponseEntity.ok(teamService.getTeamPlayers(teamId));
    }

    @PostMapping("/team/{teamId}/players")
    public ResponseEntity<TeamPlayer> addPlayer(@PathVariable Long teamId, @Valid @RequestBody CreatePlayerRequest request, @AuthenticationPrincipal AppUserDetails user){
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.addTeamPlayer(teamId, request, user.getId()));
        //.status et pas .ok pour le code http qui est mis a 201 ce qui correspond a un create.
        //.ok est pour un code 200 en mode ça a marché.
    }

    @DeleteMapping("/team/{teamId}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long teamId, @AuthenticationPrincipal AppUserDetails user){
        teamService.deleteTeam(teamId, user.getId());
        return ResponseEntity.noContent().build();
    }
}
