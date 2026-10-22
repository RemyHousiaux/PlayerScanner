package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.model.Match;
import org.example.model.Team;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchPlayerRepository matchPlayer;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;


    public MatchService(MatchRepository matchRepository, MatchPlayerRepository matchPlayer, TeamRepository teamRepository, PlayerRepository playerRepository) {
        this.matchRepository = matchRepository;
        this.matchPlayer = matchPlayer;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
    }


    @Transactional
    public Match createMatch(Long homeTeamId, Long awayTeamId, LocalDateTime matchDate) {
        Team homeTeam = teamRepository.findById(homeTeamId).orElseThrow(() -> new RuntimeException("Équipe domicile introuvable avec l'id : " + homeTeamId));

        Team awayTeam = teamRepository.findById(awayTeamId).orElseThrow(() -> new RuntimeException("Équipe domicile introuvable avec l'id : " + awayTeamId));

        Match match = new Match();
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setMatchDate(matchDate);
        return matchRepository.save(match);
    }

}
