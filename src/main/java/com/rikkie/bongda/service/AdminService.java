package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Role;
import com.rikkie.bongda.entity.User;
import com.rikkie.bongda.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private PlayerRepository playerRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private NewsRepository newsRepository;
    @Autowired private UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("tournamentsCount", tournamentRepository.count());
        stats.put("teamsCount", teamRepository.count());
        stats.put("playersCount", playerRepository.count());
        stats.put("matchesCount", matchRepository.count());
        stats.put("newsCount", newsRepository.count());
        stats.put("usersCount", userRepository.count());
        return stats;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUserRole(Long userId, String roleStr) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));
        Role role = Role.valueOf(roleStr.toUpperCase());
        user.setRole(role);
        return userRepository.save(user);
    }
}
