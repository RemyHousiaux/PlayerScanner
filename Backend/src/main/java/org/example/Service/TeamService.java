package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.Exception.ConflictException;
import org.example.Exception.ForbiddenException;
import org.example.Exception.NotFoundException;
import org.example.dto.Team.*;
import org.example.model.Club;
import org.example.model.Match;
import org.example.model.Player;
import org.example.model.Team;
import org.example.repository.ClubRepository;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository, MatchRepository matchRepository, PlayerRepository playerRepository, ClubRepository clubRepository, UserRepository userRepository){
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.playerRepository = playerRepository;
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<TeamName> getTeamList(Long clubId){
        if (!clubRepository.existsById(clubId)) {
            throw new NotFoundException("Club not found: " + clubId);
        }
        List<Team> teams = teamRepository.findTeamsByClubId(clubId);
        List<TeamName> teamsList = teams.stream().map(team -> new TeamName(team.getId(),team.getName())).toList();

        return teamsList;
    }



    @Transactional
    public List<TeamMatch> getTeamMatches(Long teamId){
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Team not found: " + teamId);
        }
        List<Match> matches = matchRepository.findMatchesForTeam(teamId);
        List<TeamMatch> teamMatches = matches.stream().map(match -> new TeamMatch(match.getId(),match.getHomeTeam().getName(),match.getAwayTeam().getName(),match.getMatchDate(),match.getStatus())).toList();
        return teamMatches;
    }



    // Les équipes que cet utilisateur a le droit de modifier (liste vide s'il n'est pas coach)
    @Transactional
    public List<Long> getCoachedTeamIds(Long userId){
        return teamRepository.findIdsByCoachId(userId);
    }



    // N'importe quel coach connecté peut créer une équipe : il en devient le coach
    @Transactional
    public TeamName createTeam(Long clubId, CreateTeamRequest request, Long userId){
        Club club = clubRepository.findById(clubId).orElseThrow(() -> new NotFoundException("Club not found: " + clubId));

        String name = request.name().strip();
        if (teamRepository.existsByClubIdAndNameIgnoreCase(clubId, name)) {
            throw new ConflictException("Ce club a déjà une équipe nommée « " + name + " ».");
        }

        // getReferenceById ne lit pas la base : on a juste besoin de l'id pour remplir coach_id
        Team team = new Team(name, club, userRepository.getReferenceById(userId));
        Team saved = teamRepository.save(team);
        return new TeamName(saved.getId(), saved.getName());
    }



    @Transactional
    public TeamDetails getTeamById(Long id){
        Team team = teamRepository.findById(id).orElseThrow(() -> new NotFoundException("Team not found: " + id));
        return new TeamDetails(team.getId(),team.getName(),team.isGhost() ? null : team.getClub().getId());
    }



    @Transactional
    public List<TeamPlayer> getTeamPlayers(Long teamId){
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Team not found: " + teamId);
        }
        return playerRepository.findPlayersByTeamId(teamId).stream().map(player -> new TeamPlayer(player.getId(),player.getFirstName(), player.getLastName(), player.getPreferredPosition() == null ? null : player.getPreferredPosition().getLabel())).toList();
    }


    @Transactional
    public void deleteTeam(Long teamId, Long userId){
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new NotFoundException(" Team not found: " + teamId));
        if (!team.isCoachedBy(userId)){
            throw new ForbiddenException("Vous n'etes pas le coach de cette équipe");
        }
        Club club = team.getClub(); // gardé ici, car team.setClub(null) plus bas l'effacerait

        boolean hasRealOpponent = false;
        for (Match match : matchRepository.findMatchesForTeam(teamId)) {
            Team opponent = match.getHomeTeam().getId().equals(teamId) ? match.getAwayTeam() : match.getHomeTeam();
            if (opponent.isGhost()) {
                matchRepository.delete(match);
                // Un fantôme peut servir à plusieurs matchs : on le supprime seulement s'il ne sert plus
                if (matchRepository.findMatchesForTeam(opponent.getId()).isEmpty()) {
                    teamRepository.delete(opponent);
                }
            } else {
                hasRealOpponent = true;
            }
        }

        if (hasRealOpponent) {
            // L'autre coach garde son match : l'équipe devient un fantôme
            team.getPlayers().clear();
            team.setCoach(null);
            team.setClub(null);
            teamRepository.save(team);
        } else {
            teamRepository.delete(team);
        }

        if (!teamRepository.existsByClubId(club.getId())){
            clubRepository.delete(club);
        }
    }


    @Transactional
    public TeamPlayer addTeamPlayer(Long teamId, CreatePlayerRequest request, Long userId){
        Team team = teamRepository.findById(teamId).orElseThrow(() -> new NotFoundException("Team not found: " + teamId));
        if (!team.isCoachedBy(userId)) {
            throw new ForbiddenException("Vous n'êtes pas le coach de cette équipe");
        }
        Player player = new Player();
        player.setTeam(team);
        player.setFirstName(request.firstName());
        player.setLastName(request.lastName());
        player.setPreferredPosition(request.position());
        player.setCreatedAt(Instant.now());

        Player saved = playerRepository.save(player);

        return new TeamPlayer(saved.getId(), saved.getFirstName(), saved.getLastName(), saved.getPreferredPosition() == null ? null : saved.getPreferredPosition().getLabel());
    }



}
