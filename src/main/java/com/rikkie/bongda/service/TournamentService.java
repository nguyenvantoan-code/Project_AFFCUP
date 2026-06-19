package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.repository.TournamentRepository;
import com.rikkie.bongda.repository.AwardRepository;
import com.rikkie.bongda.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TournamentService {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private AwardRepository awardRepository;

    @Autowired
    private TeamRepository teamRepository;

    public List<Tournament> getAllTournaments() {
        return tournamentRepository.findAll();
    }

    public List<Team> getChampionTeams() {
        return tournamentRepository.findAll().stream()
                .map(Tournament::getChampionTeam)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    public Tournament getTournamentById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tournament không tồn tại với id: " + id));
    }

    public Tournament createTournament(Tournament tournament) {
        return tournamentRepository.save(tournament);
    }

    public Tournament updateTournament(Long id, Tournament tournamentDetails) {
        Tournament tournament = getTournamentById(id);
        tournament.setYear(tournamentDetails.getYear());
        tournament.setSeason(tournamentDetails.getSeason());
        tournament.setHostCountry(tournamentDetails.getHostCountry());
        tournament.setStartDate(tournamentDetails.getStartDate());
        tournament.setEndDate(tournamentDetails.getEndDate());
        tournament.setLogoUrl(tournamentDetails.getLogoUrl());
        tournament.setDescription(tournamentDetails.getDescription());
        return tournamentRepository.save(tournament);
    }

    public void deleteTournament(Long id) {
        Tournament tournament = getTournamentById(id);
        tournamentRepository.delete(tournament);
    }
}
