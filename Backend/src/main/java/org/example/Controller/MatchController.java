package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Service.AppUserDetails;
import org.example.Service.MatchService;
import org.example.dto.Match.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;


    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping
    public ResponseEntity<CreateMatchResponse> createMatch(@Valid @RequestBody CreateMatchRequest request, @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matchService.createMatch(request, user.getId()));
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
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.placePlayer(matchId, teamId, slot, request.playerId(), user.getId() ));
    }

    @DeleteMapping("/{matchId}/teams/{teamId}/lineup/{slot}")
    public ResponseEntity<MatchResponse> clearSlot(
            @PathVariable Long matchId,
            @PathVariable Long teamId,
            @PathVariable int slot,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.clearSlot(matchId, teamId, slot, user.getId()));
    }

    @PostMapping("/{matchId}/start")
    public ResponseEntity<MatchResponse> startMatch(
            @PathVariable Long matchId,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.startMatch(matchId, user.getId()));
    }

    @PostMapping("/{matchId}/end")
    public ResponseEntity<MatchResponse> endMatch(
            @PathVariable Long matchId,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.endMatch(matchId, user.getId()));
    }

    @PostMapping("/{matchId}/resume")
    public ResponseEntity<MatchResponse> resumeMatch(
            @PathVariable Long matchId,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.resumeMatch(matchId, user.getId()));
    }

    @PostMapping("/{matchId}/pause")
    public ResponseEntity<MatchResponse> pauseMatch(
            @PathVariable Long matchId,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.pauseMatch(matchId, user.getId()));
    }

    @PutMapping("/{matchId}/opponent")
    public ResponseEntity<MatchResponse> linkOpponent(
            @PathVariable Long matchId,
            @Valid @RequestBody LinkOpponentRequest request,
            @AuthenticationPrincipal AppUserDetails user) {
        return ResponseEntity.ok(matchService.linkOpponent(matchId, request.teamId(), user.getId()));
    }

}
