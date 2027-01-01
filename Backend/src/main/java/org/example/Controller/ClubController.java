package org.example.Controller;

import org.example.Service.ClubService;
import jakarta.validation.Valid;
import org.example.dto.Club.ClubSummary;
import org.example.dto.Club.CreateClubRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService){
        this.clubService = clubService;
    }

    // Réservé aux utilisateurs connectés : SecurityConfig exige une connexion pour tout ce qui n'est pas un GET
    @PostMapping
    public ResponseEntity<ClubSummary> createClub(@Valid @RequestBody CreateClubRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(clubService.createClub(request.name()));
    }

    @GetMapping("/search/{clubName}")
    public ResponseEntity<ClubSummary> getClubName(@PathVariable String clubName){
        return ResponseEntity.ok(clubService.getClubByName(clubName));
    }

    @GetMapping("/{clubId}")
    public ResponseEntity<ClubSummary> getClubById(@PathVariable Long clubId){
        return ResponseEntity.ok(clubService.getClubById(clubId));
    }

    @GetMapping
    public ResponseEntity<List<ClubSummary>> searchClubs(@RequestParam String name){
        return ResponseEntity.ok(clubService.searchClubs(name));
    }

}
