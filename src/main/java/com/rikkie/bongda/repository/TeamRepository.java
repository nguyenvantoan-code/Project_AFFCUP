package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByTournamentId(Long tournamentId);
    Optional<Team> findByApiId(Long apiId);
    Optional<Team> findByName(String name);
}
