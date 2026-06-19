package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Match;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.repository.MatchRepository;
import com.rikkie.bongda.repository.TeamRepository;
import com.rikkie.bongda.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MatchService {

    @Autowired private MatchRepository matchRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private StandingService standingService;

    public List<Match> getAllMatches() {
        return matchRepository.findAllByOrderByMatchDateDesc();
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Match getMatchById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trận đấu không tồn tại với id: " + id));
    }

    public List<Match> getMatches(Match.MatchStatus status, Long tournamentId) {
        // If both filters are provided, use combined query
        if (status != null && tournamentId != null) {
            return matchRepository.findByTournamentIdAndStatusOrderByMatchDateAsc(tournamentId, status);
        }
        // If only status filter is provided
        if (status != null) {
            return matchRepository.findByStatusOrderByMatchDateAsc(status);
        }
        // If only tournamentId filter is provided
        if (tournamentId != null) {
            return matchRepository.findByTournamentIdOrderByMatchDateAsc(tournamentId);
        }
        // If no filters are provided, return all matches sorted by date (newest first)
        return matchRepository.findAllByOrderByMatchDateDesc();
    }

    public List<Match> getMatchesByStatus(Match.MatchStatus status) {
        return matchRepository.findByStatusOrderByMatchDateAsc(status);
    }

    public List<Match> getMatchesByTournamentId(Long tournamentId) {
        return matchRepository.findByTournamentIdOrderByMatchDateAsc(tournamentId);
    }

    @Transactional
    public Match createMatch(Match match) {
        Team homeTeam = teamRepository.findById(match.getHomeTeam().getId())
                .orElseThrow(() -> new RuntimeException("Home team không tồn tại"));
        Team awayTeam = teamRepository.findById(match.getAwayTeam().getId())
                .orElseThrow(() -> new RuntimeException("Away team không tồn tại"));

        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);

        if (match.getTournament() != null && match.getTournament().getId() != null) {
            Tournament tournament = tournamentRepository.findById(match.getTournament().getId())
                    .orElseThrow(() -> new RuntimeException("Tournament không tồn tại"));
            match.setTournament(tournament);
        }

        Match savedMatch = matchRepository.save(match);
        if (savedMatch.getStatus() == Match.MatchStatus.FINISHED && savedMatch.getTournament() != null) {
            standingService.recalculateStandings(savedMatch.getTournament().getId());
        }
        return savedMatch;
    }

    @Transactional
    public void saveFromForm(Long id, Long homeTeamId, Long awayTeamId, Long tournamentId,
                             String matchDateStr, int homeScore, int awayScore,
                             String statusStr, String stadium, String round) {

        Team homeTeam = teamRepository.findById(homeTeamId)
                .orElseThrow(() -> new RuntimeException("Home team không tồn tại"));
        Team awayTeam = teamRepository.findById(awayTeamId)
                .orElseThrow(() -> new RuntimeException("Away team không tồn tại"));
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new RuntimeException("Tournament không tồn tại"));

        Match.MatchStatus status = Match.MatchStatus.valueOf(statusStr);
        LocalDateTime matchDate = LocalDateTime.parse(matchDateStr,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        Match match;
        if (id != null) {
            match = getMatchById(id);
        } else {
            match = new Match();
        }

        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setTournament(tournament);
        match.setMatchDate(matchDate);
        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setStatus(status);
        match.setStadium(stadium);
        match.setRound(round);

        matchRepository.save(match);

        if (status == Match.MatchStatus.FINISHED) {
            standingService.recalculateStandings(tournamentId);
        }
    }

    @Transactional
    public void deleteMatch(Long id) {
        Match match = getMatchById(id);
        Long tournamentId = match.getTournament() != null ? match.getTournament().getId() : null;
        matchRepository.delete(match);
        if (tournamentId != null) {
            standingService.recalculateStandings(tournamentId);
        }
    }
}
