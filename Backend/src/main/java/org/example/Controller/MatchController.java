package org.example.Controller;

import org.example.Enums.MatchPlayerRole;
import org.example.Service.MatchService;
import org.example.dto.MatchResponse;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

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

    public static class AddPlayerRequest {
        public Long playerId;
        public MatchPlayerRole role;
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
    public ResponseEntity<MatchPlayer> addPlayerToMatch(@PathVariable Long id, @RequestBody AddPlayerRequest request) {
        MatchPlayer matchPlayer = matchService.addPlayerToMatch(id, request.playerId, request.role);
        return ResponseEntity.ok(matchPlayer);
    }

}
