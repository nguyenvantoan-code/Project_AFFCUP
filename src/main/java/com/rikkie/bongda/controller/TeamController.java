package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.service.PlayerService;
import com.rikkie.bongda.service.TeamService;
import com.rikkie.bongda.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TeamController {

    @Autowired private TeamService teamService;
    @Autowired private PlayerService playerService;
    @Autowired private TournamentService tournamentService;

    // ==================== PUBLIC ====================
    @GetMapping("/teams")
    public String teamsPage(@RequestParam(required = false) Long tournamentId, Model model) {
        model.addAttribute("teams",
                tournamentId != null ? teamService.getTeamsByTournamentId(tournamentId) : teamService.getAllTeams());
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        model.addAttribute("currentTournamentId", tournamentId);
        return "teams";
    }

    @GetMapping("/teams/{id}")
    public String teamDetail(@PathVariable Long id, Model model) {
        model.addAttribute("team", teamService.getTeamById(id));
        model.addAttribute("players", playerService.getPlayersByTeamId(id));
        return "team-detail";
    }

    // ==================== ADMIN ====================
    @GetMapping("/admin/teams")
    public String adminTeams(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        return "admin/teams";
    }

    @GetMapping("/admin/teams/new")
    public String newTeamForm(Model model) {
        model.addAttribute("team", new Team());
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        return "admin/team-form";
    }

    @GetMapping("/admin/teams/{id}/edit")
    public String editTeamForm(@PathVariable Long id, Model model) {
        model.addAttribute("team", teamService.getTeamById(id));
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        return "admin/team-form";
    }

    @PostMapping("/admin/teams/save")
    public String saveTeam(@RequestParam(required = false) Long id,
                           @RequestParam String name,
                           @RequestParam(required = false) String shortName,
                           @RequestParam(required = false) String logoUrl,
                           @RequestParam(required = false) String stadium,
                           @RequestParam(required = false) String coach,
                           @RequestParam(required = false) Integer foundedYear,
                           @RequestParam(required = false) String city,
                           @RequestParam(required = false) Long tournamentId,
                           RedirectAttributes ra) {
        try {
            Team team = (id != null) ? teamService.getTeamById(id) : new Team();
            team.setName(name);
            team.setShortName(shortName != null ? shortName.toUpperCase() : null);
            team.setLogoUrl(logoUrl);
            team.setStadium(stadium);
            team.setFoundedYear(foundedYear);
            team.setCity(city);

            if (tournamentId != null) {
                team.setTournament(tournamentService.getTournamentById(tournamentId));
            } else {
                team.setTournament(null);
            }

            if (id != null) teamService.updateTeam(id, team);
            else teamService.createTeam(team);
            ra.addFlashAttribute("success", "Lưu đội bóng thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    @GetMapping("/admin/teams/{id}/delete")
    public String deleteTeam(@PathVariable Long id, RedirectAttributes ra) {
        try {
            teamService.deleteTeam(id);
            ra.addFlashAttribute("success", "Đã xóa đội bóng!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }
}
