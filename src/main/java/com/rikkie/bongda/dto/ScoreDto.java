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
public class ScoreDto {

    @JsonProperty("halftime")
    private HalfScoreDto halftime;

    @JsonProperty("fulltime")
    private HalfScoreDto fulltime;

    @JsonProperty("extratime")
    private HalfScoreDto extratime;

    @JsonProperty("penalty")
    private HalfScoreDto penalty;
}

