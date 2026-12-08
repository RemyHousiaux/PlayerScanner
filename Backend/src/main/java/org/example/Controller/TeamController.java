package org.example.Controller;

import org.example.Service.TeamService;
import org.example.dto.Team.TeamDetails;
import org.example.dto.Team.TeamMatch;
import org.example.dto.Team.TeamName;
import org.example.dto.Team.TeamPlayer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "http://localhost:5173")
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




}
