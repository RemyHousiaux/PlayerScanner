package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Enums.MatchPlayerRole;
import org.example.Exception.BadRequestException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
import org.example.dto.Match.AddPlayerToMatchResponse;
import org.example.dto.Match.CreateMatchRequest;
import org.example.dto.Match.CreateMatchResponse;
import org.example.dto.Match.MatchResponse;
import org.example.dto.Match.PlayerInMatch;
import org.example.dto.Match.UpdatePlayerRoleResponse;
import org.example.dto.Team.TeamName;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.example.model.Player;
import org.example.model.Team;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public CreateMatchResponse createMatch(CreateMatchRequest request) {
        Team homeTeam = teamRepository.findById(request.homeTeamId()).orElseThrow(() -> new NotFoundException("Équipe domicile introuvable avec l'id : " + request.homeTeamId()));

        Team awayTeam = teamRepository.findById(request.awayTeamId()).orElseThrow(() -> new NotFoundException("Équipe extérieure introuvable avec l'id : " + request.awayTeamId()));

        Match match = new Match();
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setMatchDate(request.matchDate());
        Match saved = matchRepository.save(match);

        return new CreateMatchResponse(saved.getId(), saved.getHomeTeam().getId(), saved.getHomeTeam().getName(), saved.getAwayTeam().getId(), saved.getAwayTeam().getName(), saved.getCreatedAt(), saved.getMatchDate(), saved.getStatus());
    }

    @Transactional
    public AddPlayerToMatchResponse addPlayerToMatch(Long matchId, Long playerId, MatchPlayerRole role){
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new NotFoundException("Match introuvable avec l'id : " + matchId));

        Player player = playerRepository.findById(playerId).orElseThrow(() -> new NotFoundException("Joueur introuvable avec l'id : " + playerId));

        MatchPlayer matchPlayer = new MatchPlayer(match,player,role);
        MatchPlayer saved = matchPlayerRepository.save(matchPlayer);
        return new AddPlayerToMatchResponse(saved.getMatch().getId(), saved.getPlayer().getId(), saved.getPlayer().getFirstName(), saved.getPlayer().getLastName(), saved.getPlayer().getTeam().getName(), saved.getRole());
    }

    @Transactional
    public MatchResponse getMatchById(Long matchId){
        Match match = matchRepository.findMatchWithTeamsById(matchId).orElseThrow(() -> new NotFoundException("Match not found: " + matchId));

        List<PlayerInMatch> players = matchPlayerRepository.findMatchLineUpByMatchId(matchId).stream().map(matchPlayer -> new PlayerInMatch(matchPlayer.getPlayer().getId(),matchPlayer.getPlayer().getTeam().getId(),matchPlayer.getPlayer().getFirstName(),matchPlayer.getPlayer().getLastName(),matchPlayer.getRole(),matchPlayer.getSlot())).toList();

        TeamName homeTeam = new TeamName(match.getHomeTeam().getId(), match.getHomeTeam().getName());
        TeamName awayTeam = new TeamName(match.getAwayTeam().getId(), match.getAwayTeam().getName());

        return new MatchResponse(match.getId(), homeTeam, awayTeam, players, match.getMatchDate(), match.getStatus());
    }

    @Transactional
    public UpdatePlayerRoleResponse updatePlayerRole(
            Long matchId, Long playerId, MatchPlayerRole role) {

        MatchPlayer matchPlayer = matchPlayerRepository.findMatchPlayer(matchId, playerId).orElseThrow(() -> new NotFoundException("Player is not in this match"));

        matchPlayer.setRole(role);
        if (role == MatchPlayerRole.REMPLACANT) {
            matchPlayer.setSlot(null); // un remplaçant n'occupe pas de rond sur le terrain
        }
        MatchPlayer saved = matchPlayerRepository.save(matchPlayer);

        return new UpdatePlayerRoleResponse(saved.getMatch().getId(),saved.getPlayer().getId(),saved.getRole());
    }

    @Transactional
    public void removePlayerFromMatch(Long matchId, Long playerId) {
        MatchPlayer matchPlayer = matchPlayerRepository.findMatchPlayer(matchId, playerId).orElseThrow(() -> new NotFoundException("Player is not in this match"));

        matchPlayerRepository.delete(matchPlayer);
    }

    // Place un joueur dans un rond du terrain. S'il y avait déjà quelqu'un, il est remplacé.
    @Transactional
    public MatchResponse placePlayer(Long matchId, Long teamId, int slot, Long playerId, String username) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new NotFoundException("Match introuvable avec l'id : " + matchId));
        Player player = playerRepository.findById(playerId).orElseThrow(() -> new NotFoundException("Joueur introuvable avec l'id : " + playerId));

        if (slot < 1 || slot > 11) {
            throw new BadRequestException("Le poste doit être compris entre 1 et 11");
        }
        boolean isHomeTeam = teamId.equals(match.getHomeTeam().getId());
        boolean isAwayTeam = teamId.equals(match.getAwayTeam().getId());
        if (!isHomeTeam && !isAwayTeam) {
            throw new BadRequestException("Cette équipe ne joue pas ce match");
        }

        Team team = isHomeTeam ? match.getHomeTeam() : match.getAwayTeam();
        if (!team.isCoachedBy(username)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }

        if (!teamId.equals(player.getTeam().getId())) {
            throw new BadRequestException("Ce joueur ne fait pas partie de cette équipe");
        }

        MatchPlayer placed = null;
        for (MatchPlayer matchPlayer : matchPlayerRepository.findMatchLineUpByMatchId(matchId)) {
            boolean isSamePlayer = matchPlayer.getPlayer().getId().equals(playerId);

            if (isSamePlayer && placed == null) {
                placed = matchPlayer; // déjà dans le match : on le déplace au lieu de l'ajouter deux fois
            } else if (isSamePlayer || isInSlot(matchPlayer, teamId, slot)) {
                matchPlayerRepository.delete(matchPlayer);
            }
        }

        if (placed == null) {
            placed = new MatchPlayer(match, player, MatchPlayerRole.TITULAIRE);
        }
        placed.setRole(MatchPlayerRole.TITULAIRE);
        placed.setSlot(slot);
        matchPlayerRepository.save(placed);

        return getMatchById(matchId);
    }

    // Vide un rond du terrain
    @Transactional
    public MatchResponse clearSlot(Long matchId, Long teamId, int slot, String username) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new NotFoundException("Team not found: " + teamId));
        if (!team.isCoachedBy(username)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }

        for (MatchPlayer matchPlayer : matchPlayerRepository.findMatchLineUpByMatchId(matchId)) {
            if (isInSlot(matchPlayer, teamId, slot)) {
                matchPlayerRepository.delete(matchPlayer);
            }
        }
        return getMatchById(matchId);
    }

    private boolean isInSlot(MatchPlayer matchPlayer, Long teamId, int slot) {
        return matchPlayer.getSlot() != null
                && matchPlayer.getSlot() == slot
                && matchPlayer.getPlayer().getTeam().getId().equals(teamId);
    }

}
