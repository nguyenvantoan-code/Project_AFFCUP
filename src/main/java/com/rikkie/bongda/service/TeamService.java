package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.repository.TeamRepository;
import com.rikkie.bongda.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TournamentRepository tournamentRepository;

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team không tồn tại với id: " + id));
    }

    public List<Team> getTeamsByTournamentId(Long tournamentId) {
        return teamRepository.findByTournamentId(tournamentId);
    }

    public Team createTeam(Team team) {
        if (team.getTournament() != null && team.getTournament().getId() != null) {
            Tournament tournament = tournamentRepository.findById(team.getTournament().getId())
                    .orElseThrow(() -> new RuntimeException("Tournament không tồn tại"));
            team.setTournament(tournament);
        }
        return teamRepository.save(team);
    }

    public Team updateTeam(Long id, Team teamDetails) {
        Team team = getTeamById(id);
        team.setName(teamDetails.getName());
        team.setShortName(teamDetails.getShortName());
        team.setLogoUrl(teamDetails.getLogoUrl());
        team.setStadium(teamDetails.getStadium());
        team.setFoundedYear(teamDetails.getFoundedYear());
        team.setCity(teamDetails.getCity());

        if (teamDetails.getTournament() != null && teamDetails.getTournament().getId() != null) {
            Tournament tournament = tournamentRepository.findById(teamDetails.getTournament().getId())
                    .orElseThrow(() -> new RuntimeException("Tournament không tồn tại"));
            team.setTournament(tournament);
        } else {
            team.setTournament(null);
        }

        return teamRepository.save(team);
    }

    public void deleteTeam(Long id) {
        Team team = getTeamById(id);
        teamRepository.delete(team);
    }
}
