package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Player;
import com.rikkie.bongda.service.PlayerService;
import com.rikkie.bongda.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class PlayerController {

    @Autowired private PlayerService playerService;
    @Autowired private TeamService teamService;

    // ==================== ADMIN ====================
    @GetMapping("/admin/players")
    public String adminPlayers(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        return "admin/players";
    }

    @GetMapping("/admin/players/new")
    public String newPlayerForm(Model model) {
        model.addAttribute("player", new Player());
        model.addAttribute("teams", teamService.getAllTeams());
        model.addAttribute("positions", Player.Position.values());
        return "admin/player-form";
    }

    @GetMapping("/admin/players/{id}/edit")
    public String editPlayerForm(@PathVariable Long id, Model model) {
        model.addAttribute("player", playerService.getPlayerById(id));
        model.addAttribute("teams", teamService.getAllTeams());
        model.addAttribute("positions", Player.Position.values());
        return "admin/player-form";
    }

    @PostMapping("/admin/players/save")
    public String savePlayer(@RequestParam(required = false) Long id,
                             @RequestParam String name,
                             @RequestParam String position,
                             @RequestParam(required = false) Integer jerseyNumber,
                             @RequestParam(required = false) String nationality,
                             @RequestParam(required = false) String dateOfBirth,
                             @RequestParam(required = false) Integer goals,
                             @RequestParam(required = false) Integer assists,
                             @RequestParam(required = false) Integer yellowCards,
                             @RequestParam(required = false) Integer redCards,
                             @RequestParam(required = false) String photoUrl,
                             @RequestParam(required = false) Long teamId,
                             RedirectAttributes ra) {
        try {
            Player player = (id != null) ? playerService.getPlayerById(id) : new Player();
            player.setName(name);
            player.setPosition(Player.Position.valueOf(position));
            player.setJerseyNumber(jerseyNumber);
            player.setNationality(nationality);
            player.setDateOfBirth(dateOfBirth != null && !dateOfBirth.isBlank() ? LocalDate.parse(dateOfBirth) : null);
            player.setGoals(goals != null ? goals : 0);
            player.setAssists(assists != null ? assists : 0);
            player.setYellowCards(yellowCards != null ? yellowCards : 0);
            player.setRedCards(redCards != null ? redCards : 0);
            player.setPhotoUrl(photoUrl);
            player.setTeam(teamId != null ? teamService.getTeamById(teamId) : null);

            if (id != null) playerService.updatePlayer(id, player);
            else playerService.createPlayer(player);
            ra.addFlashAttribute("success", "Lưu cầu thủ thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/players";
    }

    @GetMapping("/admin/players/{id}/delete")
    public String deletePlayer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            playerService.deletePlayer(id);
            ra.addFlashAttribute("success", "Đã xóa cầu thủ!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/players";
    }
}
