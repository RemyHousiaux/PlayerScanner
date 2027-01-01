package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Enums.MatchPlayerRole;
import org.example.Enums.MatchStatus;
import org.example.Exception.BadRequestException;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
import org.example.dto.Match.*;
import org.example.model.*;
import org.example.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchPlayerRepository matchPlayerRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final PlayerStatRepository playerStatRepository;
    private final RatingClient ratingClient;

    public MatchService(MatchRepository matchRepository, MatchPlayerRepository matchPlayerRepository, TeamRepository teamRepository, PlayerRepository playerRepository, PlayerStatRepository playerStatRepository, RatingClient ratingClient) {
        this.matchRepository = matchRepository;
        this.matchPlayerRepository = matchPlayerRepository;
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
        this.playerStatRepository = playerStatRepository;
        this.ratingClient = ratingClient;
    }



    @Transactional
    public CreateMatchResponse createMatch(CreateMatchRequest request, Long userId) {
        // L'adversaire est soit une équipe de PlayerScanner, soit un simple nom : exactement l'un des deux
        boolean hasOpponentTeam = request.opponentTeamId() != null;
        boolean hasOpponentName = request.opponentName() != null && !request.opponentName().isBlank();
        if (hasOpponentTeam == hasOpponentName) {
            throw new BadRequestException("Choisis une équipe adverse ou donne le nom de l'adversaire, mais pas les deux");
        }

        // Seul le coach de l'équipe peut créer son match. On le vérifie avant tout enregistrement
        Team team = teamRepository.findById(request.teamId()).orElseThrow(() -> new NotFoundException("Équipe introuvable avec l'id : " + request.teamId()));
        if (!team.isCoachedBy(userId)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }

        Team opponent;
        if (hasOpponentTeam) {
            if (request.opponentTeamId().equals(request.teamId())) {
                throw new BadRequestException("Une équipe ne peut pas jouer contre elle-même");
            }
            opponent = teamRepository.findById(request.opponentTeamId()).orElseThrow(() -> new NotFoundException("Équipe adverse introuvable avec l'id : " + request.opponentTeamId()));
            if (matchAlreadyExists(request.teamId(), request.opponentTeamId(), request.matchDate())) {
                throw new ConflictException("Un match entre ces deux équipes existe déjà ce jour-là. Tu le trouveras dans les matchs de ton équipe.");
            }

        } else {
            opponent = teamRepository.save(Team.ghost(request.opponentName().strip()));
        }

        // atHome décide de quel côté va chaque équipe
        Match match = new Match();
        match.setHomeTeam(request.atHome() ? team : opponent);
        match.setAwayTeam(request.atHome() ? opponent : team);
        match.setMatchDate(request.matchDate());
        Match saved = matchRepository.save(match);

        return new CreateMatchResponse(saved.getId(), saved.getHomeTeam().getId(), saved.getHomeTeam().getName(), saved.getAwayTeam().getId(), saved.getAwayTeam().getName(), saved.getCreatedAt(), saved.getMatchDate(), saved.getStatus());
    }

    @Transactional
    public MatchResponse getMatchById(Long matchId){
        Match match = matchRepository.findMatchWithTeamsById(matchId).orElseThrow(() -> new NotFoundException("Match not found: " + matchId));

        List<PlayerStat> matchStats = playerStatRepository.findByMatchIdOrderById(matchId);
        List<MatchPlayer> lineUp = matchPlayerRepository.findMatchLineUpByMatchId(matchId);
        Map<Long, BigDecimal> ratings = ratingClient.getRatings(pointsByPlayer(lineUp, matchStats));
        List<PlayerInMatch> players = lineUp.stream().map(matchPlayer -> toPlayerInMatch(matchPlayer, matchStats, ratings)).toList();
        MatchTeam homeTeam = toMatchTeam(match.getHomeTeam());
        MatchTeam awayTeam = toMatchTeam(match.getAwayTeam());
        int homeScore = ScoreCalculator.countGoals(match.getHomeTeam(), matchStats);
        int awayScore = ScoreCalculator.countGoals(match.getAwayTeam(), matchStats);

        return new MatchResponse(match.getId(), homeTeam, awayTeam, homeScore, awayScore, players, match.getMatchDate(), match.getStatus());

    }

    // Place un joueur dans un rond du terrain. S'il y avait déjà quelqu'un, il est remplacé.
    @Transactional
    public MatchResponse placePlayer(Long matchId, Long teamId, int slot, Long playerId, Long userId) {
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
        if (!team.isCoachedBy(userId)) {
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
            } else if (isSamePlayer){
                matchPlayerRepository.delete(matchPlayer);
            } else if (isInSlot(matchPlayer, teamId, slot)) {
                leavePitch(matchPlayer);
            }
        }
        if (placed == null) {
            placed = new MatchPlayer(match, player, MatchPlayerRole.REMPLACANT);
        }
        if (match.getStatus() == MatchStatus.PROGRAMME){
            placed.setRole(MatchPlayerRole.TITULAIRE);
        }
        placed.setSlot(slot);
        matchPlayerRepository.save(placed);
        return getMatchById(matchId);
    }

    // Vide un rond du terrain
    @Transactional
    public MatchResponse clearSlot(Long matchId, Long teamId, int slot, Long userId) {
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new NotFoundException("Team not found: " + teamId));
        if (!team.isCoachedBy(userId)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }

        for (MatchPlayer matchPlayer : matchPlayerRepository.findMatchLineUpByMatchId(matchId)) {
            if (isInSlot(matchPlayer, teamId, slot)) {
                leavePitch(matchPlayer);
            }
        }
        return getMatchById(matchId);
    }

    @Transactional
    public MatchResponse startMatch(Long matchId, Long userId) {
        Match match = findMatchAsCoach(matchId, userId);
        if (match.getStatus() != MatchStatus.PROGRAMME) {
            throw new ConflictException("Seul un match programmé peut être démarré");
        }
        match.setStatus(MatchStatus.EN_COURS);
        matchRepository.save(match);
        return getMatchById(matchId);
    }

    // La mi-temps : le match est en pause jusqu'à ce qu'un coach le reprenne
    @Transactional
    public MatchResponse pauseMatch(Long matchId, Long userId) {
        Match match = findMatchAsCoach(matchId, userId);
        if (match.getStatus() != MatchStatus.EN_COURS) {
            throw new ConflictException("Seul un match en cours peut être mis en pause");
        }
        match.setStatus(MatchStatus.MI_TEMPS);
        matchRepository.save(match);
        return getMatchById(matchId);
    }


    // si le match se termine du a une erreur du coach
    @Transactional
    public MatchResponse resumeMatch(Long matchId, Long userId){
        Match match = findMatchAsCoach(matchId, userId);
        if (match.getStatus() != MatchStatus.MI_TEMPS && match.getStatus() != MatchStatus.FINI) {
            throw new ConflictException("Seul un match à la mi-temps ou terminé peut être repris");
        }
        match.setStatus(MatchStatus.EN_COURS);
        matchRepository.save(match);
        return getMatchById(matchId);
    }

    @Transactional
    public MatchResponse endMatch(Long matchId, Long userId){
        Match match = findMatchAsCoach(matchId,userId);
        if (match.getStatus() != MatchStatus.EN_COURS){
            throw new ConflictException("Seul un match en cours peut être terminé");
        }
        match.setStatus(MatchStatus.FINI);
        matchRepository.save(match);
        return getMatchById(matchId);
    }

    // Remplace l'adversaire fantôme par une vraie équipe. Seulement avant le match : après, le score changerait
    @Transactional
    public MatchResponse linkOpponent(Long matchId, Long opponentTeamId, Long userId){
        Match match = findMatchAsCoach(matchId, userId);
        if (match.getStatus() != MatchStatus.PROGRAMME){
            throw new ConflictException("Le match est déjà lancé. Tu ne peux plus changer d'adversaire.");
        }
        boolean ghostAtHome = match.getHomeTeam().isGhost();
        Team ghost = ghostAtHome ? match.getHomeTeam() : match.getAwayTeam();
        Team myTeam = ghostAtHome ? match.getAwayTeam() : match.getHomeTeam();

        if (!ghost.isGhost()){
            throw new ConflictException("L'adversaire est déjà une équipe de PlayerScanner");
        }
        Team opponent = teamRepository.findById(opponentTeamId).orElseThrow(() -> new NotFoundException("Équipe adverse introuvable avec l'id : " + opponentTeamId));
        if (opponent.isGhost() || opponentTeamId.equals(myTeam.getId())){
            throw new BadRequestException("Cette équipe ne peut pas être l'adversaire");
        }
        if (matchAlreadyExists(myTeam.getId(), opponentTeamId, match.getMatchDate())) {
            throw new ConflictException("Un match entre ces deux équipes existe déjà ce jour-là. Tu le trouveras dans les matchs de ton équipe.");
        }
        if (ghostAtHome){
            match.setHomeTeam(opponent);
        }else {
            match.setAwayTeam(opponent);
        }
        matchRepository.save(match);
        if (matchRepository.findMatchesForTeam(ghost.getId()).isEmpty()){
            teamRepository.delete(ghost);
        }
        return getMatchById(matchId);
    }

    // Renvoie le match si l'utilisateur coache l'une des deux équipes, sinon lance une exception
    private Match findMatchAsCoach(Long matchId, Long userId) {
        Match match = matchRepository.findMatchWithTeamsById(matchId).orElseThrow(() -> new NotFoundException("Match introuvable avec l'id : " + matchId));
        boolean isCoach = match.getHomeTeam().isCoachedBy(userId) || match.getAwayTeam().isCoachedBy(userId);
        if (!isCoach) {
            throw new ForbiddenException("Vous n'êtes le coach d'aucune des deux équipes");
        }
        return match;
    }



    private MatchTeam toMatchTeam(Team team) {
        return new MatchTeam(team.getId(), team.getName(), team.isGhost());
    }


    // Les points de chaque joueur du match : la clé est l'id du joueur
    private Map<Long, List<BigDecimal>> pointsByPlayer(List<MatchPlayer> lineUp, List<PlayerStat> matchStats) {
        Map<Long, List<BigDecimal>> pointsByPlayer = new HashMap<>();
        for (MatchPlayer matchPlayer : lineUp) {
            pointsByPlayer.put(matchPlayer.getPlayer().getId(), new ArrayList<>());
        }
        for (PlayerStat stat : matchStats) {
            List<BigDecimal> points = pointsByPlayer.get(stat.getPlayer().getId());
            if (points != null) { // null : ce joueur n'est plus dans la composition
                points.add(stat.getPointsImpact());
            }
        }
        return pointsByPlayer;
    }


    private PlayerInMatch toPlayerInMatch(MatchPlayer matchPlayer, List<PlayerStat> matchStats, Map<Long, BigDecimal> ratings){
        Player player = matchPlayer.getPlayer();

        // filter garde seulement les éléments qui respectent la condition (l'id du joueur de l'élément stat doit être égal à l'id du joueur donné)
        List<PlayerStat> playerStats = matchStats.stream().filter(playerStat -> playerStat.getPlayer().getId().equals(player.getId())).toList();
        BigDecimal rating = ratings.get(player.getId()); // null si le service de notes ne répond pas
        List<PlayerAction> actions = playerStats.stream().map(playerStat -> new PlayerAction(playerStat.getId(), playerStat.getActionType().getLabel())).toList();

        return new PlayerInMatch(player.getId(),player.getTeam().getId(),player.getFirstName(),player.getLastName(),matchPlayer.getRole(),matchPlayer.getSlot(),rating,actions);

    }

    // Le joueur quitte son rond. Une fois le match commencé, on le garde pour ne pas perdre sa note et ses actions
    private void leavePitch(MatchPlayer matchPlayer){
        if (matchPlayer.getMatch().getStatus() == MatchStatus.PROGRAMME){
            matchPlayerRepository.delete(matchPlayer);
        }else {
            matchPlayer.setSlot(null);
            matchPlayerRepository.save(matchPlayer);
        }
    }

    // Vrai si ces deux équipes ont déjà un match ce jour-là, peu importe l'heure et qui reçoit
    private boolean matchAlreadyExists(Long teamId, Long opponentId, LocalDateTime matchDate) {
        for (Match match : matchRepository.findMatchesForTeam(teamId)) {
            boolean sameOpponent = opponentId.equals(match.getHomeTeam().getId()) || opponentId.equals(match.getAwayTeam().getId());
            boolean sameDay = match.getMatchDate().toLocalDate().equals(matchDate.toLocalDate());
            if (sameOpponent && sameDay) {
                return true;
            }
        }
        return false;
    }


    private boolean isInSlot(MatchPlayer matchPlayer, Long teamId, int slot) {
        return matchPlayer.getSlot() != null
                && matchPlayer.getSlot() == slot
                && matchPlayer.getPlayer().getTeam().getId().equals(teamId);
    }

}
