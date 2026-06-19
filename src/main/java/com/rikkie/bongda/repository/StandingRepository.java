package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Standing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StandingRepository extends JpaRepository<Standing, Long> {
    List<Standing> findByTournamentIdOrderByPointsDescGoalsForDesc(Long tournamentId);
    Optional<Standing> findByTeamIdAndTournamentId(Long teamId, Long tournamentId);
}
