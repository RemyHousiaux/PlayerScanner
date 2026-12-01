package org.example.Service;

import org.example.dto.Team.TeamName;
import org.example.model.Team;
import org.example.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository){
        this.teamRepository = teamRepository;
    }

    public List<TeamName> getTeamList(Long clubId){
        List<Team> teams = teamRepository.findTeamsByClubId(clubId);
        List<TeamName> teamsList = teams.stream().map(team -> new TeamName(team.getId(),team.getName())).toList();

        return teamsList;
    }
}
