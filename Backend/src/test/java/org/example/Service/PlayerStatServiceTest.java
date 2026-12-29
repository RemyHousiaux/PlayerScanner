package org.example.Service;

import org.example.Enums.ActionType;
import org.example.Enums.MatchStatus;
import org.example.Exception.BadRequestException;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
import org.example.model.*;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.PlayerStatRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlayerStatServiceTest {
    @Mock private PlayerStatRepository playerStatRepository;
    @Mock private MatchPlayerRepository matchPlayerRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private PlayerStatService playerStatService;

    // Un joueur dans un match, dont l'équipe est entraînée par l'utilisateur 1
    private MatchPlayer matchPlayerCoachedByUser1() {
        User coach = new User();
        coach.setId(1L);
        Team team = new Team();
        team.setCoach(coach);
        Player player = new Player();
        player.setTeam(team);
        MatchPlayer matchPlayer = new MatchPlayer();
        Match match = new Match();
        match.setStatus(MatchStatus.EN_COURS);
        matchPlayer.setMatch(match);
        matchPlayer.setPlayer(player);
        return matchPlayer;
    }

    // Une action d'un joueur dont l'équipe est entraînée par l'utilisateur 1
    private PlayerStat statCoachedByUser1() {
        MatchPlayer matchPlayer = matchPlayerCoachedByUser1();
        PlayerStat stat = new PlayerStat();
        stat.setPlayer(matchPlayer.getPlayer());
        stat.setMatch(matchPlayer.getMatch());
        return stat;
    }



    @Test
    void addAction_coach_savesTheAction() {
        MatchPlayer matchPlayer = matchPlayerCoachedByUser1();
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L, 20L)).thenReturn(Optional.of(matchPlayer));

        playerStatService.addAction(10L, 20L, ActionType.BUT, 1L);

        ArgumentCaptor<PlayerStat> stat = ArgumentCaptor.forClass(PlayerStat.class);
        verify(playerStatRepository).save(stat.capture());
        assertSame(matchPlayer.getPlayer(), stat.getValue().getPlayer());
        assertEquals(ActionType.BUT, stat.getValue().getActionType());
        assertEquals(new BigDecimal("1"), stat.getValue().getPointsImpact());
    }

    @Test
    void addAction_notTheCoach_throwsForbidden(){
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L,20L)).thenReturn(Optional.of(matchPlayerCoachedByUser1()));
        assertThrows(ForbiddenException.class,() -> playerStatService.addAction(10L,20L,ActionType.BUT,2L));
        verify(playerStatRepository, never()).save(any());
    }

    @Test
    void addAction_playerNotInMatch_throwsNotFound(){
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L,20L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> playerStatService.addAction(10L, 20L, ActionType.BUT, 1L));
        verify(playerStatRepository, never()).save(any());
    }

    @Test
    void deleteAction_coach_deletesTheAction() {
        PlayerStat stat = statCoachedByUser1();
        when(playerStatRepository.findById(57L)).thenReturn(Optional.of(stat));
        playerStatService.deleteAction(57L, 1L);
        verify(playerStatRepository).delete(stat);
    }
    @Test
    void deleteAction_notTheCoach_throwsForbidden() {
        when(playerStatRepository.findById(57L)).thenReturn(Optional.of(statCoachedByUser1()));
        assertThrows(ForbiddenException.class, () -> playerStatService.deleteAction(57L, 2L));
        verify(playerStatRepository, never()).delete(any());
    }
    @Test
    void deleteAction_statDoesNotExist_throwsNotFound() {
        when(playerStatRepository.findById(57L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> playerStatService.deleteAction(57L, 1L));
        verify(playerStatRepository, never()).delete(any());
    }

    @Test
    void addAction_matchNotStarted_throwsConflict() {
        MatchPlayer matchPlayer = matchPlayerCoachedByUser1();
        matchPlayer.getMatch().setStatus(MatchStatus.PROGRAMME);
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L, 20L)).thenReturn(Optional.of(matchPlayer));

        assertThrows(ConflictException.class, () -> playerStatService.addAction(10L, 20L, ActionType.BUT, 1L));
        verify(playerStatRepository, never()).save(any());
    }

    @Test
    void deleteAction_matchNotStarted_throwsConflict() {
        PlayerStat stat = statCoachedByUser1();
        stat.getMatch().setStatus(MatchStatus.PROGRAMME);
        when(playerStatRepository.findById(57L)).thenReturn(Optional.of(stat));

        assertThrows(ConflictException.class, () -> playerStatService.deleteAction(57L, 1L));
        verify(playerStatRepository, never()).delete(any());
    }

    @Test
    void addAction_goalConcededByGoalkeeper_savesTheAction() {
        MatchPlayer goalkeeper = matchPlayerCoachedByUser1();
        goalkeeper.setSlot(1);
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L, 20L)).thenReturn(Optional.of(goalkeeper));

        playerStatService.addAction(10L, 20L, ActionType.GOAL_CONCEDE, 1L);

        verify(playerStatRepository).save(any());
    }

    @Test
    void addAction_goalConcededByAnotherPlayer_throwsBadRequest() {
        MatchPlayer defender = matchPlayerCoachedByUser1();
        defender.setSlot(3);
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L, 20L)).thenReturn(Optional.of(defender));

        assertThrows(BadRequestException.class, () -> playerStatService.addAction(10L, 20L, ActionType.GOAL_CONCEDE, 1L));
        verify(playerStatRepository, never()).save(any());
    }

    @Test
    void addAction_goalConcededByUnplacedPlayer_throwsBadRequest() {
        when(matchPlayerRepository.findFirstByMatchIdAndPlayerId(10L, 20L)).thenReturn(Optional.of(matchPlayerCoachedByUser1()));

        assertThrows(BadRequestException.class, () -> playerStatService.addAction(10L, 20L, ActionType.GOAL_CONCEDE, 1L));
        verify(playerStatRepository, never()).save(any());
    }



}
