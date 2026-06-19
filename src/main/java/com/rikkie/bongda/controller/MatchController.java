package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Match;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.service.MatchService;
import com.rikkie.bongda.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MatchController {

    @Autowired private MatchService matchService;
    @Autowired private TournamentService tournamentService;

    // ==================== PUBLIC ====================
    // ==================== PUBLIC ====================
    @GetMapping("/matches")
    public String matchesPage(@RequestParam(required = false) String status,
                              @RequestParam(value = "tournamentId", required = false) Long tournamentId,
                              Model model) {
        // Tự động làm sạch chuỗi status nếu rỗng
        if (status != null && status.isBlank()) {
            status = null;
        }

        // Nếu tournamentId bị null (người dùng vào thẳng /matches không kèm ID), lấy giải mới nhất làm mặc định
        if (tournamentId == null) {
            List<Tournament> tournaments = tournamentService.getAllTournaments();
            if (!tournaments.isEmpty()) {
                tournamentId = tournaments.get(0).getId();
            }
        }

        // Parse status từ String sang Enum
        Match.MatchStatus matchStatus = null;
        if (status != null) {
            try {
                matchStatus = Match.MatchStatus.valueOf(status);
            } catch (Exception ignored) {
                matchStatus = null;
            }
        }

        // Lấy danh sách trận đấu
        model.addAttribute("matches", matchService.getMatches(matchStatus, tournamentId));
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentTournamentId", tournamentId);

        return "matches";
    }

    @GetMapping("/matches/{id}")
    public String matchDetail(@PathVariable Long id, Model model) {
        Match match = matchService.getMatchById(id);
        model.addAttribute("match", match);
        model.addAttribute("events", match.getEvents());
        return "match-detail";
    }

    // ==================== ADMIN ====================
    @GetMapping("/admin/matches")
    public String adminMatches(Model model) {
        model.addAttribute("matches", matchService.getAllMatches());
        return "admin/matches";
    }

    @GetMapping("/admin/matches/new")
    public String newMatchForm(Model model) {
        model.addAttribute("match", new Match());
        model.addAttribute("teams", matchService.getAllTeams());
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        model.addAttribute("statuses", Match.MatchStatus.values());
        return "admin/match-form";
    }

    @GetMapping("/admin/matches/{id}/edit")
    public String editMatchForm(@PathVariable Long id, Model model) {
        model.addAttribute("match", matchService.getMatchById(id));
        model.addAttribute("teams", matchService.getAllTeams());
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        model.addAttribute("statuses", Match.MatchStatus.values());
        return "admin/match-form";
    }

    @PostMapping("/admin/matches/save")
    public String saveMatch(@RequestParam(required = false) Long id,
                            @RequestParam Long homeTeamId,
                            @RequestParam Long awayTeamId,
                            @RequestParam Long tournamentId,
                            @RequestParam String matchDate,
                            @RequestParam int homeScore,
                            @RequestParam int awayScore,
                            @RequestParam String status,
                            @RequestParam(required = false) String stadium,
                            @RequestParam(required = false) String round,
                            RedirectAttributes ra) {
        try {
            matchService.saveFromForm(id, homeTeamId, awayTeamId, tournamentId,
                    matchDate, homeScore, awayScore, status, stadium, round);
            ra.addFlashAttribute("success", "Lưu trận đấu thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/matches";
    }

    @GetMapping("/admin/matches/{id}/delete")
    public String deleteMatch(@PathVariable Long id, RedirectAttributes ra) {
        try {
            matchService.deleteMatch(id);
            ra.addFlashAttribute("success", "Đã xóa trận đấu!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/matches";
    }
}