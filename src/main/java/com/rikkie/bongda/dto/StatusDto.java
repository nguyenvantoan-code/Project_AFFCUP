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
public class StatusDto {

    @JsonProperty("long")
    private String longStatus;

    @JsonProperty("short")
    private String shortStatus;

    @JsonProperty("elapsed")
    private Integer elapsed;
}

