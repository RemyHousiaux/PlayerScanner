package org.example.Controller;

import org.example.Service.ClubService;
import org.example.dto.Club.ClubSummary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService){
        this.clubService = clubService;
    }

    @GetMapping("/search/{clubName}")
    public ResponseEntity<ClubSummary> getClubName(@PathVariable String clubName){
        return ResponseEntity.ok(clubService.getClubByName(clubName));
    }

    @GetMapping("/{clubId}")
    public ResponseEntity<ClubSummary> getClubById(@PathVariable Long clubId){
        return ResponseEntity.ok(clubService.getClubById(clubId));
    }
}
