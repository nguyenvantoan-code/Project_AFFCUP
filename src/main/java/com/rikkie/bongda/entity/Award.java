package com.rikkie.bongda.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "awards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Award {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "award_type", length = 50, nullable = false)
    private AwardType awardType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id")
    // Chặn Jackson tò mò sang các danh sách con của Tournament
    @JsonIgnoreProperties({"awards", "matches", "teams", "championTeam", "runnerUpTeam", "hibernateLazyInitializer", "handler"})
    private Tournament tournament;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    // Chặn Jackson tò mò sang Team của Player
    @JsonIgnoreProperties({"team", "awards", "hibernateLazyInitializer", "handler"})
    private Player player;

    @Column(length = 500)
    private String description;

    // Optional numeric value, e.g. goals for Golden Boot
    private Integer value;

    public enum AwardType {
        GOLDEN_BOOT,
        BEST_PLAYER,
        BEST_GOALKEEPER,
        BEST_YOUNG_PLAYER,
        MVP
    }
}