package org.example.Service;

import org.example.Enums.MatchStatus;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.model.Match;
import org.example.model.Team;
import org.example.model.User;
import org.example.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

// Démarrer, terminer et reprendre un match
@ExtendWith(MockitoExtension.class)
class MatchStatusTest {

    @Mock private MatchRepository matchRepository;
    @Mock private MatchPlayerRepository matchPlayerRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private PlayerStatRepository playerStatRepository;
    @Mock private RatingClient ratingClient;

    @InjectMocks private MatchService matchService;

    private Match match;

    // Le match 10 : l'utilisateur 1 coache l'équipe à domicile, l'utilisateur 2 celle à l'extérieur
    @BeforeEach
    void setUp() {
        match = new Match();
        match.setHomeTeam(teamCoachedBy(1L));
        match.setAwayTeam(teamCoachedBy(2L));
        when(matchRepository.findMatchWithTeamsById(10L)).thenReturn(Optional.of(match));
    }

    private Team teamCoachedBy(Long userId) {
        User coach = new User();
        coach.setId(userId);
        Team team = new Team();
        team.setCoach(coach);
        return team;
    }

    @Test
    void startMatch_homeCoach_startsTheMatch() {
        matchService.startMatch(10L, 1L);

        assertEquals(MatchStatus.EN_COURS, match.getStatus());
        verify(matchRepository).save(match);
    }

    @Test
    void startMatch_awayCoach_startsTheMatch() {
        matchService.startMatch(10L, 2L);

        assertEquals(MatchStatus.EN_COURS, match.getStatus());
        verify(matchRepository).save(match);
    }

    @Test
    void startMatch_notACoachOfThisMatch_throwsForbidden() {
        assertThrows(ForbiddenException.class, () -> matchService.startMatch(10L, 3L));

        assertEquals(MatchStatus.PROGRAMME, match.getStatus());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void startMatch_finishedMatch_throwsConflict() {
        match.setStatus(MatchStatus.FINI);

        assertThrows(ConflictException.class, () -> matchService.startMatch(10L, 1L));

        assertEquals(MatchStatus.FINI, match.getStatus());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void endMatch_matchInProgress_endsTheMatch() {
        match.setStatus(MatchStatus.EN_COURS);

        matchService.endMatch(10L, 1L);

        assertEquals(MatchStatus.FINI, match.getStatus());
        verify(matchRepository).save(match);
    }

    @Test
    void endMatch_matchNotStarted_throwsConflict() {
        assertThrows(ConflictException.class, () -> matchService.endMatch(10L, 1L));

        assertEquals(MatchStatus.PROGRAMME, match.getStatus());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void resumeMatch_finishedMatch_resumesTheMatch() {
        match.setStatus(MatchStatus.FINI);

        matchService.resumeMatch(10L, 2L);

        assertEquals(MatchStatus.EN_COURS, match.getStatus());
        verify(matchRepository).save(match);
    }

    @Test
    void resumeMatch_matchNotStarted_throwsConflict() {
        assertThrows(ConflictException.class, () -> matchService.resumeMatch(10L, 1L));

        assertEquals(MatchStatus.PROGRAMME, match.getStatus());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void pauseMatch_matchInProgress_pausesTheMatch() {
        match.setStatus(MatchStatus.EN_COURS);

        matchService.pauseMatch(10L, 1L);

        assertEquals(MatchStatus.MI_TEMPS, match.getStatus());
        verify(matchRepository).save(match);
    }

    @Test
    void pauseMatch_matchNotStarted_throwsConflict() {
        assertThrows(ConflictException.class, () -> matchService.pauseMatch(10L, 1L));

        assertEquals(MatchStatus.PROGRAMME, match.getStatus());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void resumeMatch_halfTime_resumesTheMatch() {
        match.setStatus(MatchStatus.MI_TEMPS);

        matchService.resumeMatch(10L, 1L);

        assertEquals(MatchStatus.EN_COURS, match.getStatus());
        verify(matchRepository).save(match);
    }

}
