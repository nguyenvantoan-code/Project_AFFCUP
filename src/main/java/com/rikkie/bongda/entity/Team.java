package com.rikkie.bongda.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_id", unique = true)
    private Long apiId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "short_name", length = 10)
    private String shortName;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(length = 100)
    private String stadium;

    @Column(name = "founded_year")
    private Integer foundedYear;
    @Column(length = 100)
    private String nickname; // Biệt danh (Ví dụ: Những chiến binh sao vàng)

    @Column(name = "fifa_code", length = 10)
    private String fifaCode;

    @Column(length = 255)
    private String achievements; // Thành tích AFF Cup
    @Column(length = 50)
    private String city;
    // Trong Team.java
    @JsonIgnore // Thêm dòng này
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Player> players;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tournament_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Tournament tournament;
}
