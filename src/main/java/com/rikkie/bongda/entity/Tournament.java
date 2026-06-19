package com.rikkie.bongda.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "tournaments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_id", unique = true)
    private Long apiId;

    // Optional display name (e.g. "AFF Championship") kept for compatibility
    @Column(length = 100)
    private String name;

    // Year of the tournament (e.g. 2020)
    @Column(nullable = false)
    private Integer year;

    // Optional season label
    @Column(length = 50)
    private String season;

    // Host country for that edition
    @Column(name = "host_country", length = 100)
    private String hostCountry;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(length = 500)
    private String description;

    // Champion and runner-up relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "champion_team_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Team championTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runnerup_team_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Team runnerUpTeam;

    // Trong Tournament.java
    @JsonIgnore // Thêm dòng này
    @OneToMany(mappedBy = "tournament", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Match> matches;

    @JsonIgnore // Thêm dòng này
    @OneToMany(mappedBy = "tournament", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Award> awards;

}
