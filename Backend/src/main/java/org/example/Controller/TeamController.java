package org.example.Controller;

import org.example.Service.TeamService;
import org.example.dto.Team.TeamMatch;
import org.example.dto.Team.TeamName;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/team/{teamId}/matches")
    public ResponseEntity<List<TeamMatch>> getListOfMatches( @PathVariable Long teamId){
        return ResponseEntity.ok(teamService.getTeamMatches(teamId));
    }



}
