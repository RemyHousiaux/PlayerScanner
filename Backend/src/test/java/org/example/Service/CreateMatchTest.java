package org.example.Service;

import org.example.Exception.ForbiddenException;
import org.example.dto.Match.CreateMatchRequest;
import org.example.model.Team;
import org.example.model.User;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateMatchTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock private MatchPlayerRepository matchPlayerRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private PlayerRepository playerRepository;

    @InjectMocks
    private MatchService matchService;

    @Test
    void createMatch_userCoachesNeitherTeam_throwsForbidden() {
        // 1. Préparer : deux équipes entraînées par coach_jean
        User coach = new User();
        coach.setUsername("coach_jean");
        Team homeTeam = new Team();
        homeTeam.setCoach(coach);
        Team awayTeam = new Team();
        awayTeam.setCoach(coach);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(homeTeam));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(awayTeam));

        CreateMatchRequest request = new CreateMatchRequest(1L, 2L, LocalDateTime.of(2027, 1, 10, 15, 0));

        ForbiddenException e = assertThrows(ForbiddenException.class,
                () -> matchService.createMatch(request, "spectateur_luc"));

        assertEquals("Vous n'êtes le coach d'aucune de ces deux équipes", e.getMessage());
        verify(matchRepository, never()).save(any());
    }
}
