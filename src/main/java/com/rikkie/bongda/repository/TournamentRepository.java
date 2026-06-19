package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    Optional<Tournament> findByApiId(Long apiId);
    List<Tournament> findAllByOrderByYearDesc();
    Optional<Tournament> findByYear(Integer year);
    List<Tournament> findByYearBetweenOrderByYearDesc(Integer startYear, Integer endYear);
}
