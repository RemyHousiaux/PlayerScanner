package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Exception.NotFoundException;
import org.example.dto.Club.ClubSummary;
import org.example.model.Club;
import org.example.repository.ClubRepository;
import org.springframework.stereotype.Service;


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

}
