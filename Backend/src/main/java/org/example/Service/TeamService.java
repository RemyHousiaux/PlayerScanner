package org.example.Service;

import org.example.dto.Team.TeamMatch;
import org.example.dto.Team.TeamName;
import org.example.model.Match;
import org.example.model.Team;
import org.example.repository.MatchRepository;
import org.example.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;

    public TeamService(TeamRepository teamRepository, MatchRepository matchRepository){
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    public List<TeamName> getTeamList(Long clubId){
        List<Team> teams = teamRepository.findTeamsByClubId(clubId);
        List<TeamName> teamsList = teams.stream().map(team -> new TeamName(team.getId(),team.getName())).toList();

        return teamsList;
    }

    public List<TeamMatch> getTeamMatches(Long teamId){
        List<Match> matches = matchRepository.findMatchesForTeam(teamId);
        List<TeamMatch> teamMatches = matches.stream().map(match -> new TeamMatch(match.getId(),match.getHomeTeam().getName(),match.getAwayTeam().getName(),match.getMatchDate(),match.getStatus())).toList();
        return teamMatches;
    }


}
