package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByStatusOrderByMatchDateAsc(Match.MatchStatus status);
    List<Match> findByTournamentIdOrderByMatchDateAsc(Long tournamentId);
    List<Match> findByTournamentIdAndStatusOrderByMatchDateAsc(Long tournamentId, Match.MatchStatus status);
    List<Match> findAllByOrderByMatchDateDesc();
    Optional<Match> findByFixtureId(Long fixtureId);
}
