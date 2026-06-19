package com.rikkie.bongda.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "standings", uniqueConstraints = @UniqueConstraint(columnNames = {"team_id", "tournament_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Standing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tournament"})
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Tournament tournament;

    @Builder.Default
    private Integer played = 0;
    @Builder.Default
    private Integer won = 0;
    @Builder.Default
    private Integer drawn = 0;
    @Builder.Default
    private Integer lost = 0;

    @Builder.Default
    @Column(name = "goals_for")
    private Integer goalsFor = 0;

    @Builder.Default
    @Column(name = "goals_against")
    private Integer goalsAgainst = 0;

    @Builder.Default
    private Integer points = 0;

    public Integer getGoalDifference() {
        return (goalsFor != null ? goalsFor : 0) - (goalsAgainst != null ? goalsAgainst : 0);
    }
}
