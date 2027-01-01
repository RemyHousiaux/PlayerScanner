package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Exception.ConflictException;
import org.example.Exception.NotFoundException;
import org.example.dto.Club.ClubSummary;
import org.example.model.Club;
import org.example.repository.ClubRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ClubService {

    private final ClubRepository clubRepository;

    public ClubService(ClubRepository clubRepository){
        this.clubRepository = clubRepository;
    }

    @Transactional
    public ClubSummary getClubByName(String name){

        Club club = clubRepository.findClubByName(name).orElseThrow(() -> new NotFoundException("Club not found : " + name));
        return new ClubSummary(club.getId(), club.getName());
    }

    @Transactional
    public ClubSummary getClubById(Long id){
        Club club = clubRepository.findById(id).orElseThrow(() -> new NotFoundException("Club not found : " + id));
        return new ClubSummary(club.getId(),club.getName());
    }

    @Transactional
    public ClubSummary createClub(String rawName){
        String name = rawName.strip(); // "  FC Namur " devient "FC Namur"
        if (clubRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Le club « " + name + " » existe déjà : cherche-le depuis l'accueil.");
        }
        Club saved = clubRepository.save(new Club(name));
        return new ClubSummary(saved.getId(), saved.getName());
    }

    // Recherche pendant la saisie : "bi" trouve "RFC Bioul"
    @Transactional
    public List<ClubSummary> searchClubs(String text){
        List<Club> clubs = clubRepository.findTop10ByNameContainingIgnoreCaseOrderByName(text.strip());
        return clubs.stream().map(club -> new ClubSummary(club.getId(), club.getName())).toList();
    }


}
