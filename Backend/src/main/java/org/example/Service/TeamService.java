package org.example.Service;

import jakarta.transaction.Transactional;
import org.example.dto.Team.TeamDetails;
import org.example.dto.Team.TeamMatch;
import org.example.dto.Team.TeamName;
import org.example.dto.Team.TeamPlayer;
import org.example.model.Match;
import org.example.model.Team;
import org.example.repository.MatchRepository;
import org.example.repository.PlayerRepository;
import org.example.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;

    public TeamService(TeamRepository teamRepository, MatchRepository matchRepository, PlayerRepository playerRepository){
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.playerRepository = playerRepository;
    }

    @Transactional
    public List<TeamName> getTeamList(Long clubId){
        List<Team> teams = teamRepository.findTeamsByClubId(clubId);
        List<TeamName> teamsList = teams.stream().map(team -> new TeamName(team.getId(),team.getName())).toList();

        return teamsList;
    }

    @Transactional
    public List<TeamMatch> getTeamMatches(Long teamId){
        List<Match> matches = matchRepository.findMatchesForTeam(teamId);
        List<TeamMatch> teamMatches = matches.stream().map(match -> new TeamMatch(match.getId(),match.getHomeTeam().getName(),match.getAwayTeam().getName(),match.getMatchDate(),match.getStatus())).toList();
        return teamMatches;
    }

    @Transactional
    public TeamDetails getTeamById(Long id){
        Team team = teamRepository.findById(id).orElseThrow(() -> new RuntimeException("Team not found: " + id));
        return new TeamDetails(team.getId(),team.getName(),team.getClub().getId());
    }

    @Transactional
    public List<TeamPlayer> getTeamPlayers(Long teamId){
        return playerRepository.findPlayersByTeamId(teamId).stream().map(player -> new TeamPlayer(player.getId(),player.getFirstName(), player.getLastName(), player.getPreferredPosition() == null ? null : player.getPreferredPosition().getLabel())).toList();
    }

}
