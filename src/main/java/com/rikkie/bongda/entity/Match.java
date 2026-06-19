package com.rikkie.bongda.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fixture_id", unique = true)
    private Long fixtureId;
    @Column(name = "highlight_url",length = 500)
    private String highlightUrl;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_team_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tournament"})
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "away_team_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tournament"})
    private Team awayTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Tournament tournament;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"match"})
    private List<MatchEvent> events;

    @Column(name = "match_date")
    private LocalDateTime matchDate;

    @Builder.Default
    @Column(name = "home_score")
    private Integer homeScore = 0;

    @Builder.Default
    @Column(name = "away_score")
    private Integer awayScore = 0;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MatchStatus status = MatchStatus.UPCOMING;

    @Column(length = 100)
    private String stadium;

    @Column(length = 50)
    private String round;

    public enum MatchStatus {
        UPCOMING, LIVE, FINISHED
    }
}
