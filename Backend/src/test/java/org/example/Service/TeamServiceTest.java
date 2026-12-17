package org.example.Service;
import org.example.Exception.ForbiddenException;
import org.example.dto.Team.CreatePlayerRequest;
import org.example.model.*;
import org.example.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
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

    @InjectMocks
    private TeamService teamService;

    private final CreatePlayerRequest request = new CreatePlayerRequest("Axel", "Witsel", null);

    @Test
    void addTeamPlayer_userIsNotTheCoach_throwsForbidden() {
        // 1. Préparer : une équipe entraînée par coach_jean
        User coach = new User();
        coach.setUsername("coach_jean");
        Team team = new Team();
        team.setCoach(coach);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        // 2. Agir : quelqu'un d'autre essaie d'ajouter un joueur
        assertThrows(ForbiddenException.class,
                () -> teamService.addTeamPlayer(1L, request, "spectateur_luc"));

        // 3. Vérifier : rien n'est enregistré
        verify(playerRepository, never()).save(any());
    }

}
