package org.example.Service;

import org.example.Exception.BadRequestException;
import org.example.Exception.ForbiddenException;
import org.example.dto.Match.CreateMatchRequest;
import org.example.model.Match;
import org.example.model.Team;
import org.example.model.User;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    private final LocalDateTime date = LocalDateTime.of(2027, 1, 10, 15, 0);

    // Une équipe entraînée par l'utilisateur 1
    private Team teamCoachedByUser1() {
        User coach = new User();
        coach.setId(1L);
        Team team = new Team();
        team.setCoach(coach);
        return team;
    }

    @Test
    void createMatch_userCoachesNeitherTeam_throwsForbidden() {
        // 1. Préparer : deux équipes entraînées par l'utilisateur 1
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(teamCoachedByUser1()));

        CreateMatchRequest request = new CreateMatchRequest(1L, 2L, null, date);

        ForbiddenException e = assertThrows(ForbiddenException.class,
                () -> matchService.createMatch(request, 2L));

        assertEquals("Vous n'êtes le coach d'aucune de ces deux équipes", e.getMessage());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_opponentName_createsGhostTeamWithoutClubOrCoach() {
        // 1. Préparer : save() renvoie ce qu'on lui donne, comme le ferait la base
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 2. Agir : l'adversaire n'existe pas dans PlayerScanner
        matchService.createMatch(new CreateMatchRequest(1L, null, " FC Inconnu ", date), 1L);

        // 3. Vérifier : une équipe fantôme est créée, et c'est elle l'adversaire du match
        ArgumentCaptor<Team> ghost = ArgumentCaptor.forClass(Team.class);
        verify(teamRepository).save(ghost.capture());
        assertEquals("FC Inconnu", ghost.getValue().getName());
        assertNull(ghost.getValue().getClub());
        assertNull(ghost.getValue().getCoach());
        assertTrue(ghost.getValue().isGhost());

        ArgumentCaptor<Match> match = ArgumentCaptor.forClass(Match.class);
        verify(matchRepository).save(match.capture());
        assertSame(ghost.getValue(), match.getValue().getAwayTeam());
    }

    @Test
    void createMatch_opponentNameButNotHomeCoach_throwsForbidden() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));

        assertThrows(ForbiddenException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, null, "FC Inconnu", date), 2L));

        // Aucune équipe fantôme ne doit être créée pour rien
        verify(teamRepository, never()).save(any());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_bothOpponentTeamAndName_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, 2L, "FC Inconnu", date), 1L));
    }

    @Test
    void createMatch_noOpponent_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, null, "   ", date), 1L));
    }
}
