package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Service.MatchService;
import org.example.dto.Match.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;


    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    public ResponseEntity<CreateMatchResponse> createMatch(@Valid @RequestBody CreateMatchRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matchService.createMatch(request, principal.getName()));
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatchById(@PathVariable Long matchId) {
        return ResponseEntity.ok(matchService.getMatchById(matchId));
    }

    @PutMapping("/{matchId}/teams/{teamId}/lineup/{slot}")
    public ResponseEntity<MatchResponse> placePlayer(
            @PathVariable Long matchId,
            @PathVariable Long teamId,
            @PathVariable int slot,
            @Valid @RequestBody PlacePlayerRequest request,
            Principal principal) {
        return ResponseEntity.ok(matchService.placePlayer(matchId, teamId, slot, request.playerId(), principal.getName() ));
    }

    @DeleteMapping("/{matchId}/teams/{teamId}/lineup/{slot}")
    public ResponseEntity<MatchResponse> clearSlot(
            @PathVariable Long matchId,
            @PathVariable Long teamId,
            @PathVariable int slot,
            Principal principal) {
        return ResponseEntity.ok(matchService.clearSlot(matchId, teamId, slot, principal.getName()));
    }

}
