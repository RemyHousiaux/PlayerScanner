package org.example.Service;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.dto.Team.CreatePlayerRequest;
import org.example.dto.Team.CreateTeamRequest;
import org.example.model.*;
import org.example.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;
    @Mock private MatchRepository matchRepository;
    @Mock private PlayerRepository playerRepository;
    @Mock private ClubRepository clubRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private TeamService teamService;

    private final CreatePlayerRequest request = new CreatePlayerRequest("Axel", "Witsel", null);

    @Test
    void addTeamPlayer_userIsNotTheCoach_throwsForbidden() {
        // 1. Préparer : une équipe entraînée par l'utilisateur 1
        User coach = new User();
        coach.setId(1L);
        Team team = new Team();
        team.setCoach(coach);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        // 2. Agir : quelqu'un d'autre essaie d'ajouter un joueur
        assertThrows(ForbiddenException.class,
                () -> teamService.addTeamPlayer(1L, request, 2L));

        // 3. Vérifier : rien n'est enregistré
        verify(playerRepository, never()).save(any());
    }

    @Test
    void createTeam_newName_makesTheCreatorItsCoach() {
        // 1. Préparer : le club 1 existe, l'utilisateur 7 est connecté
        when(clubRepository.findById(1L)).thenReturn(Optional.of(new Club("FC Namur")));
        User creator = new User();
        creator.setId(7L);
        when(userRepository.getReferenceById(7L)).thenReturn(creator);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 2. Agir
        teamService.createTeam(1L, new CreateTeamRequest(" Séniors "), 7L);

        // 3. Vérifier : l'équipe enregistrée a pour coach celui qui l'a créée
        ArgumentCaptor<Team> saved = ArgumentCaptor.forClass(Team.class);
        verify(teamRepository).save(saved.capture());
        assertEquals("Séniors", saved.getValue().getName());
        assertEquals(true, saved.getValue().isCoachedBy(7L));
    }

    @Test
    void createTeam_nameAlreadyUsedInClub_throwsConflict() {
        when(clubRepository.findById(1L)).thenReturn(Optional.of(new Club("FC Namur")));
        when(teamRepository.existsByClubIdAndNameIgnoreCase(1L, "séniors")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> teamService.createTeam(1L, new CreateTeamRequest("séniors"), 7L));

        verify(teamRepository, never()).save(any());
    }

}
