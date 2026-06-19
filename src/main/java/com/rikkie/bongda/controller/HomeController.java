package com.rikkie.bongda.controller;

import com.rikkie.bongda.service.MatchService;
import com.rikkie.bongda.service.PlayerService;
import com.rikkie.bongda.service.TournamentService;
import com.rikkie.bongda.service.TournamentQueryService;
import com.rikkie.bongda.service.AffCupDataLoader;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.entity.Award;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired private MatchService matchService;
    @Autowired private PlayerService playerService;
    @Autowired private TournamentService tournamentService;
    @Autowired private TournamentQueryService tournamentQueryService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {

        // Show upcoming/current matches (limit 4)
        model.addAttribute("matches", matchService.getAllMatches().stream().limit(4).toList());

        // Tournament history ordered by year descending (2024 -> 1996)
        java.util.List<Tournament> tournaments = tournamentQueryService.getAllTournamentsOrderByYearDesc();
        model.addAttribute("tournaments", tournaments);

        // Latest tournament (most recent, 2024)
        Tournament latest = tournaments.isEmpty() ? null : tournaments.get(0);
        if (latest != null) {
            model.addAttribute("latestTournament", latest);
            model.addAttribute("awards", latest.getAwards());
        }

        model.addAttribute("topScorers", playerService.getTopScorers().stream().limit(5).toList());
        return "home";
    }
}
