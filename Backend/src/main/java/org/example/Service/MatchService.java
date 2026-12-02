package org.example.Service;

import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.example.Enums.MatchPlayerRole;
import org.example.dto.Match.AddPlayerToMatchResponse;
import org.example.dto.Match.MatchResponse;
import org.example.dto.Match.PlayerInMatch;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchPlayerRepository matchPlayerRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final EntityManager entityManager;



    public MatchService(MatchRepository matchRepository, MatchPlayerRepository matchPlayerRepository, TeamRepository teamRepository, PlayerRepository playerRepository, EntityManager entityManager) {
        this.matchRepository = matchRepository;
        this.matchPlayerRepository = matchPlayerRepository;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
        this.entityManager = entityManager;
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
    public AddPlayerToMatchResponse addPlayerToMatch(Long matchId, Long playerId, MatchPlayerRole role){
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new RuntimeException("Match introuvable avec l'id : " + matchId));

        Player player = playerRepository.findById(playerId).orElseThrow(() -> new RuntimeException("Joueur introuvable avec l'id : " + playerId));

        MatchPlayer matchPlayer = new MatchPlayer(match,player,role);
        MatchPlayer saved = matchPlayerRepository.save(matchPlayer);
        return new AddPlayerToMatchResponse(
                saved.getMatch().getId(),
                saved.getPlayer().getId(),
                saved.getPlayer().getFirstName(),
                saved.getPlayer().getLastName(),
                saved.getPlayer().getTeam().getName(),
                saved.getRole()
        );
    }

    @Transactional
    public MatchResponse getMatchById(Long matchId){
        Match match = matchRepository.findMatchWithTeamsById(matchId).orElseThrow(() -> new RuntimeException("Match not found: " + matchId));

        List<PlayerInMatch> players = matchPlayerRepository.findMatchLineUpByMatchId(matchId).stream().map(matchPlayer -> new PlayerInMatch(matchPlayer.getPlayer().getId(),matchPlayer.getPlayer().getTeam().getId(),matchPlayer.getPlayer().getFirstName(),matchPlayer.getPlayer().getLastName(),matchPlayer.getRole())).toList();

        return new MatchResponse(match.getId(),match.getHomeTeam().getId(),match.getHomeTeam().getName(),match.getAwayTeam().getId(),match.getAwayTeam().getName(),players,match.getMatchDate(),match.getStatus());
    }

    @Transactional
    public AddPlayerToMatchResponse updatePlayerRole(
            Long matchId, Long playerId, MatchPlayerRole role) {

        MatchPlayer matchPlayer = matchPlayerRepository.findByMatch_IdAndPlayer_Id(matchId, playerId).orElseThrow(() -> new RuntimeException("Player is not in this match"));

        matchPlayer.setRole(role);
        MatchPlayer saved = matchPlayerRepository.save(matchPlayer);

        return new AddPlayerToMatchResponse(
                saved.getMatch().getId(),
                saved.getPlayer().getId(),
                saved.getPlayer().getFirstName(),
                saved.getPlayer().getLastName(),
                saved.getPlayer().getTeam().getName(),
                saved.getRole()
        );
    }

    @Transactional
    public void removePlayerFromMatch(Long matchId, Long playerId) {
        MatchPlayer matchPlayer = matchPlayerRepository.findByMatch_IdAndPlayer_Id(matchId, playerId).orElseThrow(() -> new RuntimeException("Player is not in this match"));

        matchPlayerRepository.delete(matchPlayer);
    }

}
