package org.example.Service;

import org.example.Enums.ActionType;
import org.example.Enums.MatchStatus;
import org.example.Exception.BadRequestException;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
import org.example.model.Match;
import org.example.model.MatchPlayer;
import org.example.model.PlayerStat;
import org.example.model.Team;
import org.example.repository.MatchPlayerRepository;
import org.example.repository.PlayerStatRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class PlayerStatService {
    private final PlayerStatRepository playerStatRepository;
    private final MatchPlayerRepository matchPlayerRepository;
    private final UserRepository userRepository;

    public PlayerStatService(PlayerStatRepository playerStatRepository, MatchPlayerRepository matchPlayerRepository, UserRepository userRepository) {
        this.matchPlayerRepository = matchPlayerRepository;
        this.playerStatRepository = playerStatRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void addAction(Long matchId, Long playerId, ActionType actionType, Long userId) {
        MatchPlayer matchPlayer = matchPlayerRepository.findFirstByMatchIdAndPlayerId(matchId, playerId).orElseThrow(() -> new NotFoundException("Ce joueur n'est pas dans la composition de ce match"));

        Team team = matchPlayer.getPlayer().getTeam();
        if (!team.isCoachedBy(userId)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }
        checkMatchHasStarted(matchPlayer.getMatch());
        if (actionType == ActionType.GOAL_CONCEDE && !matchPlayer.isGoalkeeper()){
            throw new BadRequestException("Seul le gardien peut concéder un goal");
        }
        PlayerStat stat = new PlayerStat();
        stat.setMatch(matchPlayer.getMatch());
        stat.setPlayer(matchPlayer.getPlayer());
        stat.setSubmittedByUser(userRepository.getReferenceById(userId));
        stat.setActionType(actionType);
        stat.setPointsImpact(actionType.getPoints());
        stat.setCreatedAt(Instant.now());
        playerStatRepository.save(stat);
    }

    @Transactional
    public void deleteAction(Long statId, Long userId) {
        PlayerStat playerStat = playerStatRepository.findById(statId).orElseThrow(() -> new NotFoundException("Cette action n'existe pas"));
        Team team = playerStat.getPlayer().getTeam();
        if (!team.isCoachedBy(userId)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }
        checkMatchHasStarted(playerStat.getMatch());
        playerStatRepository.delete(playerStat);
    }

    private void checkMatchHasStarted(Match match){
        if (match.getStatus() == MatchStatus.PROGRAMME){
            throw new ConflictException("Le match n'a pas encore commencé");
        }
    }
}
