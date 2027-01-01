package org.example.Service;

import org.example.Enums.MatchPlayerRole;
import org.example.Enums.MatchStatus;
import org.example.Exception.BadRequestException;
import org.example.Exception.ForbiddenException;
import org.example.model.*;
import org.example.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock private MatchRepository matchRepository;
    @Mock private MatchPlayerRepository matchPlayerRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private PlayerStatRepository playerStatRepository;
    @Mock private RatingClient ratingClient;

    @InjectMocks private MatchService matchService;

    @BeforeEach
    void setUp() {

        Team homeTeam = new Team();
        homeTeam.setId(1L);
        Team awayTeam = new Team();
        awayTeam.setId(2L);

        User coach = new User();
        coach.setId(1L);
        homeTeam.setCoach(coach);
        awayTeam.setCoach(coach);


        Match match = new Match();
        match.setId(1L);
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);

        Player player = new Player();
        player.setId(1L);
        player.setTeam(homeTeam);

        when(matchRepository.findById(1L)).thenReturn(Optional.of(match));
        when(playerRepository.findById(1L)).thenReturn(Optional.of(player));
    }

    @Test
    void placePlayer_slotAbove11_throwsBadRequest() {
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> matchService.placePlayer(1L, 1L, 99, 1L, 1L));

        assertEquals("Le poste doit être compris entre 1 et 11", e.getMessage());
        verify(matchPlayerRepository, never()).save(any());
    }

    @Test
    void placePlayer_teamNotInMatch_throwsBadRequest(){
        BadRequestException e = assertThrows(BadRequestException.class, () -> matchService.placePlayer(1L,100L,1,1L,1L));

        assertEquals("Cette équipe ne joue pas ce match", e.getMessage());
        verify(matchPlayerRepository, never()).save(any());
    }

    @Test
    void placePlayer_playerFromAnotherTeam_throwsBadRequest(){
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> matchService.placePlayer(1L, 2L, 1, 1L,1L));

        assertEquals("Ce joueur ne fait pas partie de cette équipe", e.getMessage());
        verify(matchPlayerRepository, never()).save(any());
    }

    @Test
    void placePlayer_freeSlot_savesPlayerInSlot() {
        // 1. Préparer : le match que placePlayer relit à la fin
        Match match = matchRepository.findById(1L).get();
        when(matchRepository.findMatchWithTeamsById(1L)).thenReturn(Optional.of(match));

        // 2. Agir : joueur 1, équipe 1, poste 5
        matchService.placePlayer(1L, 1L, 5, 1L,1L);

        // 3. Vérifier : on récupère ce qui a été donné à save()
        ArgumentCaptor<MatchPlayer> captor = ArgumentCaptor.forClass(MatchPlayer.class);
        verify(matchPlayerRepository).save(captor.capture());
        MatchPlayer saved = captor.getValue();

        assertEquals(1L, saved.getPlayer().getId());
        assertEquals(5, saved.getSlot());
        assertEquals(MatchPlayerRole.TITULAIRE, saved.getRole()); // placé avant le match
    }

    @Test
    void placePlayer_occupiedSlot_removesPreviousPlayer() {
        // 1. Préparer : comme dans le test précédent
        Match match = matchRepository.findById(1L).get();
        when(matchRepository.findMatchWithTeamsById(1L)).thenReturn(Optional.of(match));

        // NOUVEAU : le joueur 2 occupe déjà le poste 5
        Player previousPlayer = new Player();
        previousPlayer.setId(2L);
        previousPlayer.setTeam(match.getHomeTeam());

        MatchPlayer occupied = new MatchPlayer(match, previousPlayer, MatchPlayerRole.TITULAIRE);
        occupied.setSlot(5);
        when(matchPlayerRepository.findMatchLineUpByMatchId(1L)).thenReturn(List.of(occupied));


        // 2. Agir : on place le joueur 1 au même poste
        matchService.placePlayer(1L, 1L, 5, 1L,1L);

        // 3. Vérifier : l'ancien joueur a été retiré
        verify(matchPlayerRepository).delete(occupied);
    }

    @Test
    void placePlayer_userIsNotTheCoach_throwsForbidden(){
        // Agir : une demande valide, mais faite par quelqu'un d'autre
        assertThrows(ForbiddenException.class,
                () -> matchService.placePlayer(1L, 1L, 5, 1L, 2L));

        // Vérifier : rien n'est enregistré
        verify(matchPlayerRepository, never()).save(any());
    }

    @Test
    void placePlayer_matchStarted_keepsPreviousPlayerWithoutSlot() {
        // 1. Préparer : le match est en cours et le joueur 2 occupe le poste 5
        Match match = matchRepository.findById(1L).get();
        match.setStatus(MatchStatus.EN_COURS);
        when(matchRepository.findMatchWithTeamsById(1L)).thenReturn(Optional.of(match));

        Player previousPlayer = new Player();
        previousPlayer.setId(2L);
        previousPlayer.setTeam(match.getHomeTeam());
        MatchPlayer occupied = new MatchPlayer(match, previousPlayer, MatchPlayerRole.TITULAIRE);
        occupied.setSlot(5);
        when(matchPlayerRepository.findMatchLineUpByMatchId(1L)).thenReturn(List.of(occupied));

        // 2. Agir : le joueur 1 le remplace
        matchService.placePlayer(1L, 1L, 5, 1L, 1L);

        // 3. Vérifier : il n'est pas supprimé, il n'a juste plus de rond
        verify(matchPlayerRepository, never()).delete(any());
        assertNull(occupied.getSlot());
    }

    @Test
    void placePlayer_duringTheMatch_isSubstituteOnThePitch() {
        Match match = matchRepository.findById(1L).get();
        match.setStatus(MatchStatus.EN_COURS);
        when(matchRepository.findMatchWithTeamsById(1L)).thenReturn(Optional.of(match));

        matchService.placePlayer(1L, 1L, 5, 1L, 1L);

        ArgumentCaptor<MatchPlayer> captor = ArgumentCaptor.forClass(MatchPlayer.class);
        verify(matchPlayerRepository).save(captor.capture());
        assertEquals(MatchPlayerRole.REMPLACANT, captor.getValue().getRole());
        assertEquals(5, captor.getValue().getSlot());
    }

    @Test
    void placePlayer_starterComesBack_staysStarter() {
        Match match = matchRepository.findById(1L).get();
        match.setStatus(MatchStatus.EN_COURS);
        when(matchRepository.findMatchWithTeamsById(1L)).thenReturn(Optional.of(match));

        // Le joueur 1 était titulaire, puis il est sorti : il n'a plus de rond
        Player player = playerRepository.findById(1L).get();
        MatchPlayer starter = new MatchPlayer(match, player, MatchPlayerRole.TITULAIRE);
        when(matchPlayerRepository.findMatchLineUpByMatchId(1L)).thenReturn(List.of(starter));

        matchService.placePlayer(1L, 1L, 5, 1L, 1L);

        assertEquals(MatchPlayerRole.TITULAIRE, starter.getRole());
        assertEquals(5, starter.getSlot());
    }


}
