package org.example.dto.Auth;

import java.util.List;

public record CurrentUser(String username, List<Long> coachedTeamIds) {
}
