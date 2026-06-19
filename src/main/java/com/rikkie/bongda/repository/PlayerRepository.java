package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findByTeamId(Long teamId);

    @Query("SELECT p FROM Player p ORDER BY p.goals DESC, p.assists DESC")
    List<Player> findTopScorers();

    Optional<Player> findByNameAndTeamId(String name, Long teamId);
}
