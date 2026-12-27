package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Service.AppUserDetails;
import org.example.Service.MatchService;
import org.example.Service.PlayerStatService;
import org.example.dto.Match.AddActionRequest;
import org.example.dto.Match.MatchResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class PlayerStatController {
    private final PlayerStatService playerStatService;
    private final MatchService matchService;

    public PlayerStatController(PlayerStatService playerStatService, MatchService matchService){
        this.playerStatService = playerStatService;
        this.matchService = matchService;
    }

    @PostMapping("/players/{playerId}/actions")
    public ResponseEntity<MatchResponse> addAction(
            @PathVariable Long matchId,
            @PathVariable Long playerId,
            @Valid @RequestBody AddActionRequest request,
            @AuthenticationPrincipal AppUserDetails user){
        playerStatService.addAction(matchId, playerId, request.actionType(), user.getId());
        return ResponseEntity.ok(matchService.getMatchById(matchId));
    }

    @DeleteMapping("/actions/{actionId}")
    public ResponseEntity<MatchResponse> deleteAction(
            @PathVariable Long matchId,
            @PathVariable Long actionId,
            @AuthenticationPrincipal AppUserDetails user){
        playerStatService.deleteAction(actionId, user.getId());
        return ResponseEntity.ok(matchService.getMatchById(matchId));
    }

}
