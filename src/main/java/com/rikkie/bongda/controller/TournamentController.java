package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.service.StandingService;
import com.rikkie.bongda.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class TournamentController {

    @Autowired private TournamentService tournamentService;
    @Autowired private StandingService standingService;

    // ==================== PUBLIC ====================
    @GetMapping("/standings")
    public String standingsPage(@RequestParam(required = false) Long tournamentId, Model model) {
        List<Tournament> tournaments = tournamentService.getAllTournaments();
        model.addAttribute("tournaments", tournaments);

        Long activeId = tournamentId;
        if (activeId == null && !tournaments.isEmpty()) {
            activeId = tournaments.get(0).getId();
        }

        if (activeId != null) {
            model.addAttribute("standings", standingService.getStandingsByTournamentId(activeId));
            model.addAttribute("activeTournamentId", activeId);
        }
        return "standings";
    }


    // ==================== ADMIN ====================
    @GetMapping("/admin/tournaments")
    public String adminTournaments(Model model) {
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        return "admin/tournaments";
    }

    @GetMapping("/admin/tournaments/new")
    public String newTournamentForm(Model model) {
        model.addAttribute("tournament", new Tournament());
        return "admin/tournament-form";
    }

    @GetMapping("/admin/tournaments/{id}/edit")
    public String editTournamentForm(@PathVariable Long id, Model model) {
        model.addAttribute("tournament", tournamentService.getTournamentById(id));
        return "admin/tournament-form";
    }

    @PostMapping("/admin/tournaments/save")
    public String saveTournament(@RequestParam(required = false) Long id,
                                 @RequestParam String name,
                                 @RequestParam String season,
                                 @RequestParam(required = false) String logoUrl,
                                 @RequestParam(required = false) String description,
                                 RedirectAttributes ra) {
        try {
            Tournament t = (id != null) ? tournamentService.getTournamentById(id) : new Tournament();
            t.setName(name);
            t.setSeason(season);
            t.setLogoUrl(logoUrl);
            t.setDescription(description);
            if (id != null) tournamentService.updateTournament(id, t);
            else tournamentService.createTournament(t);
            ra.addFlashAttribute("success", "Lưu giải đấu thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tournaments";
    }

    @GetMapping("/admin/tournaments/{id}/delete")
    public String deleteTournament(@PathVariable Long id, RedirectAttributes ra) {
        try {
            tournamentService.deleteTournament(id);
            ra.addFlashAttribute("success", "Đã xóa giải đấu!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tournaments";
    }
}
