package com.climora.alertesnotificationsservice.web.dto;

public record VilleDto(Long id, String name, String country,
                       Double latitude, Double longitude, String timezone) {}
