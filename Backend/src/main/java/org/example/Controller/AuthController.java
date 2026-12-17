package org.example.Controller;

import org.example.Service.TeamService;
import org.example.dto.Auth.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TeamService teamService;

    public AuthController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/me")
    public CurrentUser getCurrentUser(Principal principal) {
        return new CurrentUser(principal.getName(), teamService.getCoachedTeamIds(principal.getName()));
    }
}
