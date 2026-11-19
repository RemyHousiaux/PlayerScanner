package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Enums.MatchPlayerRole;
import org.example.Service.MatchService;
import org.example.dto.AddPlayerRequest;
import org.example.dto.AddPlayerToMatchResponse;
import org.example.dto.MatchResponse;
import org.example.dto.UpdatePlayerRoleRequest;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@CrossOrigin
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;


    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }


    //DTO
    public static class MatchCreateRequest {
        public Long homeTeamId;
        public Long awayTeamId;
        public LocalDateTime matchDate;
    }


    //Method REST
    @PostMapping
    public ResponseEntity<Match> createMatch(@RequestBody MatchCreateRequest request) {
        Match match = matchService.createMatch(request.homeTeamId, request.awayTeamId, request.matchDate);

        return ResponseEntity.ok(match);
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatchById(@PathVariable Long matchId) {
        return ResponseEntity.ok(matchService.getMatchById(matchId));
    }

    @PostMapping("/{id}/players")
    public ResponseEntity<AddPlayerToMatchResponse> addPlayerToMatch(@PathVariable Long id, @RequestBody @Valid AddPlayerRequest request) {
        AddPlayerToMatchResponse matchPlayer = matchService.addPlayerToMatch(id, request.playerId, request.role);

        return ResponseEntity.ok(matchPlayer);
    }

    @PatchMapping("/{matchId}/players/{playerId}")
    public ResponseEntity<AddPlayerToMatchResponse> updatePlayerRole(
            @PathVariable Long matchId,
            @PathVariable Long playerId,
            @Valid @RequestBody UpdatePlayerRoleRequest request) {

        return ResponseEntity.ok(
                matchService.updatePlayerRole(matchId, playerId, request.role)
        );
    }

    @DeleteMapping("/{matchId}/players/{playerId}")
    public ResponseEntity<Void> removePlayerFromMatch(
            @PathVariable Long matchId,
            @PathVariable Long playerId) {

        matchService.removePlayerFromMatch(matchId, playerId);
        return ResponseEntity.noContent().build();
    }

}
