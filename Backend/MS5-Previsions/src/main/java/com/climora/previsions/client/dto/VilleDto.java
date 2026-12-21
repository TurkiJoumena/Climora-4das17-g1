// VilleDto.java
package com.climora.previsions.client.dto;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VilleDto(Long id, @JsonAlias("name") String nom, Double latitude, Double longitude) {}
