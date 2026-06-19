package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Match;
import com.rikkie.bongda.entity.Standing;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.repository.MatchRepository;
import com.rikkie.bongda.repository.StandingRepository;
import com.rikkie.bongda.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StandingService {

    @Autowired
    private StandingRepository standingRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    @Lazy
    private MatchRepository matchRepository;

    public List<Standing> getStandingsByTournamentId(Long tournamentId) {
        return standingRepository.findByTournamentIdOrderByPointsDescGoalsForDesc(tournamentId);
    }

    @Transactional
    public void recalculateStandings(Long tournamentId) {
        // Fetch all teams in the tournament
        List<Team> teams = teamRepository.findByTournamentId(tournamentId);

        // Fetch all finished matches in this tournament
        List<Match> finishedMatches = matchRepository.findByTournamentIdOrderByMatchDateAsc(tournamentId)
                .stream()
                .filter(m -> m.getStatus() == Match.MatchStatus.FINISHED)
                .toList();

        // Remove old standings for this tournament
        List<Standing> oldStandings = standingRepository.findByTournamentIdOrderByPointsDescGoalsForDesc(tournamentId);
        standingRepository.deleteAll(oldStandings);

        // Map to hold standings in-memory during calculation
        Map<Long, Standing> standingMap = new HashMap<>();
        for (Team team : teams) {
            Standing standing = Standing.builder()
                    .team(team)
                    .tournament(team.getTournament())
                    .played(0)
                    .won(0)
                    .drawn(0)
                    .lost(0)
                    .goalsFor(0)
                    .goalsAgainst(0)
                    .points(0)
                    .build();
            standingMap.put(team.getId(), standing);
        }

        // Calculate based on finished matches
        for (Match match : finishedMatches) {
            Team home = match.getHomeTeam();
            Team away = match.getAwayTeam();

            Standing homeStanding = standingMap.get(home.getId());
            Standing awayStanding = standingMap.get(away.getId());

            // If a team isn't in the map (e.g. tournament mismatched), initialize it
            if (homeStanding == null) {
                homeStanding = createDefaultStanding(home, match.getTournament());
                standingMap.put(home.getId(), homeStanding);
            }
            if (awayStanding == null) {
                awayStanding = createDefaultStanding(away, match.getTournament());
                standingMap.put(away.getId(), awayStanding);
            }

            int homeScore = match.getHomeScore() != null ? match.getHomeScore() : 0;
            int awayScore = match.getAwayScore() != null ? match.getAwayScore() : 0;

            homeStanding.setPlayed(homeStanding.getPlayed() + 1);
            awayStanding.setPlayed(awayStanding.getPlayed() + 1);

            homeStanding.setGoalsFor(homeStanding.getGoalsFor() + homeScore);
            homeStanding.setGoalsAgainst(homeStanding.getGoalsAgainst() + awayScore);

            awayStanding.setGoalsFor(awayStanding.getGoalsFor() + awayScore);
            awayStanding.setGoalsAgainst(awayStanding.getGoalsAgainst() + homeScore);

            if (homeScore > awayScore) {
                homeStanding.setWon(homeStanding.getWon() + 1);
                homeStanding.setPoints(homeStanding.getPoints() + 3);
                awayStanding.setLost(awayStanding.getLost() + 1);
            } else if (homeScore < awayScore) {
                awayStanding.setWon(awayStanding.getWon() + 1);
                awayStanding.setPoints(awayStanding.getPoints() + 3);
                homeStanding.setLost(homeStanding.getLost() + 1);
            } else {
                homeStanding.setDrawn(homeStanding.getDrawn() + 1);
                homeStanding.setPoints(homeStanding.getPoints() + 1);
                awayStanding.setDrawn(awayStanding.getDrawn() + 1);
                awayStanding.setPoints(awayStanding.getPoints() + 1);
            }
        }

        // Save all calculated standings
        standingRepository.saveAll(standingMap.values());
    }

    private Standing createDefaultStanding(Team team, Tournament tournament) {
        return Standing.builder()
                .team(team)
                .tournament(tournament)
                .played(0)
                .won(0)
                .drawn(0)
                .lost(0)
                .goalsFor(0)
                .goalsAgainst(0)
                .points(0)
                .build();
    }
}
