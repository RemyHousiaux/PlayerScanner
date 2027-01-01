package org.example.Service;

import org.example.Enums.MatchStatus;
import org.example.Exception.ConflictException;
import org.example.model.Club;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkOpponentTest {

    @Mock private MatchRepository matchRepository;
    @Mock private MatchPlayerRepository matchPlayerRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private PlayerStatRepository playerStatRepository;
    @Mock private RatingClient ratingClient;

    @InjectMocks private MatchService matchService;

    private final LocalDateTime date = LocalDateTime.of(2027, 1, 10, 15, 0);
    private final Team myTeam = realTeam(1L);
    private final Team opponent = realTeam(2L);
    private final Team ghost = Team.ghost("Lustin");
    private final Match match = new Match(myTeam, ghost, date);

    // Une vraie équipe : elle a un club, contrairement à un fantôme
    private static Team realTeam(Long id) {
        Team team = new Team();
        team.setId(id);
        team.setClub(new Club());
        return team;
    }

    @BeforeEach
    void setUp() {
        User coach = new User();
        coach.setId(1L);
        myTeam.setCoach(coach);
        ghost.setId(9L);
        when(matchRepository.findMatchWithTeamsById(5L)).thenReturn(Optional.of(match));
    }

    @Test
    void linkOpponent_replacesAndDeletesTheGhost() {
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));

        matchService.linkOpponent(5L, 2L, 1L);

        assertSame(myTeam, match.getHomeTeam());
        assertSame(opponent, match.getAwayTeam());
        verify(teamRepository).delete(ghost);
    }

    @Test
    void linkOpponent_ghostAtHome_replacesTheHomeTeam() {
        match.setHomeTeam(ghost);
        match.setAwayTeam(myTeam);
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));

        matchService.linkOpponent(5L, 2L, 1L);

        assertSame(opponent, match.getHomeTeam());
        assertSame(myTeam, match.getAwayTeam());
    }

    @Test
    void linkOpponent_matchStarted_throwsConflict() {
        match.setStatus(MatchStatus.EN_COURS);

        assertThrows(ConflictException.class, () -> matchService.linkOpponent(5L, 2L, 1L));

        verify(teamRepository, never()).delete(any());
    }

    @Test
    void linkOpponent_opponentIsAlreadyARealTeam_neverDeletesIt() {
        match.setAwayTeam(opponent);

        assertThrows(ConflictException.class, () -> matchService.linkOpponent(5L, 3L, 1L));

        verify(teamRepository, never()).delete(any());
    }

    @Test
    void linkOpponent_matchAlreadyExists_throwsConflict() {
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));
        // L'adversaire a déjà créé ce match de son côté
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(match, new Match(opponent, myTeam, date)));

        assertThrows(ConflictException.class, () -> matchService.linkOpponent(5L, 2L, 1L));

        verify(teamRepository, never()).delete(any());
    }

    @Test
    void linkOpponent_ghostUsedByAnotherMatch_keepsTheGhost() {
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(match));
        // Une équipe supprimée devient un fantôme, qui peut servir à plusieurs matchs
        when(matchRepository.findMatchesForTeam(9L)).thenReturn(List.of(new Match(realTeam(3L), ghost, date)));

        matchService.linkOpponent(5L, 2L, 1L);

        assertSame(opponent, match.getAwayTeam());
        verify(teamRepository, never()).delete(any());
    }

}
