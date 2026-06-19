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
public class PlayerDataDto {

    @JsonProperty("name")
    private String name;

    @JsonProperty("team")
    private String team;

    @JsonProperty("goals")
    private Integer goals;

    @JsonProperty("position")
    private String position;
}

