// SourceDto.java
package com.climora.previsions.client.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SourceDto(Long id, String nom, String urlApi, String urlTest,
                        String typeDonnees, String modeAcces,
                        Integer priorite, String statut) {}
