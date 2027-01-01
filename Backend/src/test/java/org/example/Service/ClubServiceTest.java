package org.example.Service;

import org.example.Exception.ConflictException;
import org.example.dto.Club.ClubSummary;
import org.example.model.Club;
import org.example.repository.ClubRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClubServiceTest {

    @Mock private ClubRepository clubRepository;

    @InjectMocks
    private ClubService clubService;

    @Test
    void createClub_newName_savesClubWithoutSurroundingSpaces() {
        // save() renvoie le club qu'on lui donne, comme le ferait la base
        when(clubRepository.save(any(Club.class))).thenAnswer(invocation -> invocation.getArgument(0));

        clubService.createClub("  FC Namur  ");

        ArgumentCaptor<Club> saved = ArgumentCaptor.forClass(Club.class);
        verify(clubRepository).save(saved.capture());
        assertEquals("FC Namur", saved.getValue().getName());
    }

    @Test
    void createClub_nameAlreadyUsed_throwsConflict() {
        when(clubRepository.existsByNameIgnoreCase("rfc bioul")).thenReturn(true);

        assertThrows(ConflictException.class, () -> clubService.createClub("rfc bioul"));

        verify(clubRepository, never()).save(any());
    }

    @Test
    void searchClubs_returnsTheMatchingClubs() {
        // La recherche se fait sans les espaces autour du texte
        when(clubRepository.findTop10ByNameContainingIgnoreCaseOrderByName("bi"))
                .thenReturn(List.of(new Club("FC Biesme"), new Club("RFC Bioul")));

        List<ClubSummary> clubs = clubService.searchClubs(" bi ");

        assertEquals(List.of("FC Biesme", "RFC Bioul"), clubs.stream().map(ClubSummary::name).toList());
    }

}
