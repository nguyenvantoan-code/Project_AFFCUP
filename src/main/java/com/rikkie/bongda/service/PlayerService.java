package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Player;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.repository.PlayerRepository;
import com.rikkie.bongda.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlayerService {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private TeamRepository teamRepository;

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player không tồn tại với id: " + id));
    }

    public List<Player> getPlayersByTeamId(Long teamId) {
        return playerRepository.findByTeamId(teamId);
    }

    public List<Player> getTopScorers() {
        return playerRepository.findTopScorers();
    }

    public Player createPlayer(Player player) {
        if (player.getTeam() != null && player.getTeam().getId() != null) {
            Team team = teamRepository.findById(player.getTeam().getId())
                    .orElseThrow(() -> new RuntimeException("Team không tồn tại"));
            player.setTeam(team);
        }
        return playerRepository.save(player);
    }

    public Player updatePlayer(Long id, Player playerDetails) {
        Player player = getPlayerById(id);
        player.setName(playerDetails.getName());
        player.setPosition(playerDetails.getPosition());
        player.setJerseyNumber(playerDetails.getJerseyNumber());
        player.setNationality(playerDetails.getNationality());
        player.setDateOfBirth(playerDetails.getDateOfBirth());
        player.setGoals(playerDetails.getGoals());
        player.setAssists(playerDetails.getAssists());
        player.setYellowCards(playerDetails.getYellowCards());
        player.setRedCards(playerDetails.getRedCards());
        player.setPhotoUrl(playerDetails.getPhotoUrl());

        if (playerDetails.getTeam() != null && playerDetails.getTeam().getId() != null) {
            Team team = teamRepository.findById(playerDetails.getTeam().getId())
                    .orElseThrow(() -> new RuntimeException("Team không tồn tại"));
            player.setTeam(team);
        } else {
            player.setTeam(null);
        }

        return playerRepository.save(player);
    }

    public void deletePlayer(Long id) {
        Player player = getPlayerById(id);
        playerRepository.delete(player);
    }
}
