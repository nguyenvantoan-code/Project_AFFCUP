package com.rikkie.bongda.service;

import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.repository.TournamentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class TournamentQueryService {

    @Autowired private TournamentRepository tournamentRepository;

    /**
     * Get all tournaments ordered by year descending (most recent first).
     * This is ideal for displaying on home page.
     */
    @Transactional(readOnly = true)
    public List<Tournament> getAllTournamentsOrderByYearDesc() {
        log.info("Querying all tournaments ordered by year descending");
        List<Tournament> tournaments = tournamentRepository.findAllByOrderByYearDesc();
        log.info("Found {} tournaments", tournaments.size());
        return tournaments;
    }

    /**
     * Get a specific tournament by year.
     */
    @Transactional(readOnly = true)
    public Tournament getTournamentByYear(Integer year) {
        log.debug("Querying tournament for year: {}", year);
        return tournamentRepository.findByYear(year).orElse(null);
    }

    /**
     * Get tournaments within a year range.
     */
    @Transactional(readOnly = true)
    public List<Tournament> getTournamentsByYearRange(Integer startYear, Integer endYear) {
        log.info("Querying tournaments between years {} and {}", startYear, endYear);
        List<Tournament> tournaments = tournamentRepository.findByYearBetweenOrderByYearDesc(startYear, endYear);
        log.info("Found {} tournaments in range", tournaments.size());
        return tournaments;
    }
}

