package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Award;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AwardRepository extends JpaRepository<Award, Long> {

    @Query("SELECT a FROM Award a " +
            "LEFT JOIN FETCH a.tournament " +
            "LEFT JOIN FETCH a.player p " +
            "LEFT JOIN FETCH p.team " +
            "WHERE a.tournament.id = :tournamentId")
    List<Award> findByTournamentId(@Param("tournamentId") Long tournamentId);
}