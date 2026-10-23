package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Enums.PositionOnField;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.example.model.Player;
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
    private final MatchPlayerRepository matchPlayerRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;


    public MatchService(MatchRepository matchRepository, MatchPlayerRepository matchPlayerRepository, TeamRepository teamRepository, PlayerRepository playerRepository) {
        this.matchRepository = matchRepository;
        this.matchPlayerRepository = matchPlayerRepository;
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

    @Transactional
    public MatchPlayer addPlayerToMatch(Long matchId, Long playerId, PositionOnField positionOnField){
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new RuntimeException("Match introuvable avec l'id : " + matchId));

        Player player = playerRepository.findById(playerId).orElseThrow(() -> new RuntimeException("Joueur introuvable avec l'id : " + playerId));

        MatchPlayer matchPlayer = new MatchPlayer(match,player,positionOnField);
        return matchPlayerRepository.save(matchPlayer);
    }

    @Transactional
    public Match getMatchById(Long matchId){
        return matchRepository.findById(matchId).orElseThrow(() -> new RuntimeException("Match introuvable avec l'id : " + matchId));
    }

}
