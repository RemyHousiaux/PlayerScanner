package org.example.Service;

import org.example.Exception.ForbiddenException;
import org.example.model.*;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteTeamTest {

    @Mock private TeamRepository teamRepository;
    @Mock private MatchRepository matchRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private ClubRepository clubRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private TeamService teamService;

    private final LocalDateTime date = LocalDateTime.of(2027, 1, 10, 15, 0);
    private final Club club = new Club("RFC Bioul");
    private final Team team = new Team("Bioul A", club, new User());
    private final Team ghost = Team.ghost("Lustin");

    // L'équipe 1 du club 3, entraînée par l'utilisateur 1, et un fantôme (équipe 9)
    @BeforeEach
    void setUp() {
        club.setId(3L);
        team.setId(1L);
        team.getCoach().setId(1L);
        team.getPlayers().add(new Player());
        ghost.setId(9L);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
    }

    @Test
    void deleteTeam_userIsNotTheCoach_throwsForbidden() {
        assertThrows(ForbiddenException.class, () -> teamService.deleteTeam(1L, 2L));

        verify(teamRepository, never()).delete(any());
        verify(clubRepository, never()).delete(any());
    }

    @Test
    void deleteTeam_onlyGhostOpponents_deletesEverything() {
        Match match = new Match(team, ghost, date);
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(match));
        when(matchRepository.findMatchesForTeam(9L)).thenReturn(List.of());

        teamService.deleteTeam(1L, 1L);

        verify(matchRepository).delete(match);
        verify(teamRepository).delete(ghost);
        verify(teamRepository).delete(team);
        verify(clubRepository).delete(club);
    }

    @Test
    void deleteTeam_ghostUsedByAnotherMatch_keepsTheGhost() {
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(new Match(ghost, team, date)));
        when(matchRepository.findMatchesForTeam(9L)).thenReturn(List.of(new Match(new Team(), ghost, date)));

        teamService.deleteTeam(1L, 1L);

        verify(teamRepository, never()).delete(ghost);
        verify(teamRepository).delete(team);
    }

    @Test
    void deleteTeam_realOpponent_becomesAGhost() {
        Team opponent = new Team("Lustin A", new Club("Lustin"), null);
        opponent.setId(2L);
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(new Match(opponent, team, date)));

        teamService.deleteTeam(1L, 1L);

        assertTrue(team.isGhost());
        assertNull(team.getCoach());
        assertTrue(team.getPlayers().isEmpty());
        verify(matchRepository, never()).delete(any());
        verify(teamRepository, never()).delete(any());
    }

    @Test
    void deleteTeam_clubHasAnotherTeam_keepsTheClub() {
        when(teamRepository.existsByClubId(3L)).thenReturn(true);

        teamService.deleteTeam(1L, 1L);

        verify(clubRepository, never()).delete(any());
    }
}
