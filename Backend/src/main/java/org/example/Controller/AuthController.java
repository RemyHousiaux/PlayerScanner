package org.example.Controller;

import jakarta.validation.Valid;
import org.example.Service.AppUserDetails;
import org.example.Service.TeamService;
import org.example.Service.UserService;
import org.example.dto.Auth.CurrentUser;
import org.example.dto.Auth.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TeamService teamService;
    private final UserService userService;

    public AuthController(TeamService teamService, UserService userService) {
        this.teamService = teamService;
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest request) {
        userService.registerCoach(request);
    }

    @GetMapping("/me")
    public CurrentUser getCurrentUser(@AuthenticationPrincipal AppUserDetails user) {
        return new CurrentUser(user.getDisplayName(), teamService.getCoachedTeamIds(user.getId()));
    }
}
