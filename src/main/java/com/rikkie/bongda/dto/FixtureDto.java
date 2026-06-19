package com.rikkie.bongda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FixtureDto {

    @JsonProperty("fixture")
    private FixtureInfoDto fixture;

    @JsonProperty("league")
    private LeagueDto league;

    @JsonProperty("teams")
    private TeamsDto teams;

    @JsonProperty("goals")
    private GoalsDto goals;

    @JsonProperty("score")
    private ScoreDto score;
}

