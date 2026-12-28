package com.climora.alertesnotificationsservice.client;

import com.climora.alertesnotificationsservice.web.dto.VilleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms1-localisation")
public interface VilleClient {
    @GetMapping("/api/villes/{id}")
    VilleDto findById(@PathVariable("id") Long id);
}
