package org.example.Service;

import org.example.Exception.BadRequestException;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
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
import java.util.List;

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

    // save() renvoie ce qu'on lui donne, comme le ferait la base ; on récupère ensuite le match enregistré
    private Match savedMatch() {
        ArgumentCaptor<Match> match = ArgumentCaptor.forClass(Match.class);
        verify(matchRepository).save(match.capture());
        return match.getValue();
    }

    @Test
    void createMatch_userIsNotTheTeamCoach_throwsForbidden() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));

        ForbiddenException e = assertThrows(ForbiddenException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, 2L, null, date), 2L));

        assertEquals("Vous n'êtes pas le coach de cette équipe", e.getMessage());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_teamDoesNotExist_throwsNotFoundError(){
        when(teamRepository.findById(2L)).thenReturn(Optional.empty());

        NotFoundException e = assertThrows(NotFoundException.class,
                () -> matchService.createMatch(new CreateMatchRequest(2L, true, 1L, null, date), 2L));

        assertEquals("Équipe introuvable avec l'id : 2", e.getMessage());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_atHome_putsTheCoachTeamAtHome() {
        Team myTeam = teamCoachedByUser1();
        Team opponent = new Team();
        when(teamRepository.findById(1L)).thenReturn(Optional.of(myTeam));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        matchService.createMatch(new CreateMatchRequest(1L, true, 2L, null, date), 1L);

        assertSame(myTeam, savedMatch().getHomeTeam());
        assertSame(opponent, savedMatch().getAwayTeam());
    }

    @Test
    void createMatch_away_putsTheCoachTeamAway() {
        Team myTeam = teamCoachedByUser1();
        Team opponent = new Team();
        when(teamRepository.findById(1L)).thenReturn(Optional.of(myTeam));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        matchService.createMatch(new CreateMatchRequest(1L, false, 2L, null, date), 1L);

        assertSame(opponent, savedMatch().getHomeTeam());
        assertSame(myTeam, savedMatch().getAwayTeam());
    }

    @Test
    void createMatch_opponentName_createsGhostTeamWithoutClubOrCoach() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // L'adversaire n'existe pas dans PlayerScanner, et c'est lui qui reçoit
        matchService.createMatch(new CreateMatchRequest(1L, false, null, " FC Inconnu ", date), 1L);

        ArgumentCaptor<Team> ghost = ArgumentCaptor.forClass(Team.class);
        verify(teamRepository).save(ghost.capture());
        assertEquals("FC Inconnu", ghost.getValue().getName());
        assertNull(ghost.getValue().getClub());
        assertNull(ghost.getValue().getCoach());
        assertTrue(ghost.getValue().isGhost());
        assertSame(ghost.getValue(), savedMatch().getHomeTeam());
    }

    @Test
    void createMatch_opponentNameButNotTheCoach_createsNoGhost() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));

        assertThrows(ForbiddenException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, null, "FC Inconnu", date), 2L));

        // Aucune équipe fantôme ne doit être créée pour rien
        verify(teamRepository, never()).save(any());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_againstItself_throwsBadRequest() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(teamCoachedByUser1()));

        assertThrows(BadRequestException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, 1L, null, date), 1L));

        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_bothOpponentTeamAndName_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, 2L, "FC Inconnu", date), 1L));
    }

    @Test
    void createMatch_noOpponent_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, null, "   ", date), 1L));
    }

    // L'équipe 2 a déjà créé un match contre l'équipe 1, à cette date
    private void existingMatchOn(LocalDateTime existingDate) {
        Team myTeam = teamCoachedByUser1();
        myTeam.setId(1L);
        Team opponent = new Team();
        opponent.setId(2L);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(myTeam));
        when(teamRepository.findById(2L)).thenReturn(Optional.of(opponent));
        when(matchRepository.findMatchesForTeam(1L)).thenReturn(List.of(new Match(opponent, myTeam, existingDate)));
    }

    @Test
    void createMatch_sameTeamsSameDay_throwsConflict() {
        existingMatchOn(date.plusHours(2)); // même jour, autre heure

        assertThrows(ConflictException.class,
                () -> matchService.createMatch(new CreateMatchRequest(1L, true, 2L, null, date), 1L));

        verify(matchRepository, never()).save(any());
    }

    @Test
    void createMatch_sameTeamsAnotherDay_isCreated() {
        existingMatchOn(date.plusDays(7)); // même jour de la semaine, mais une semaine plus tard
        when(matchRepository.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));

        matchService.createMatch(new CreateMatchRequest(1L, true, 2L, null, date), 1L);

        verify(matchRepository).save(any(Match.class));
    }

}
