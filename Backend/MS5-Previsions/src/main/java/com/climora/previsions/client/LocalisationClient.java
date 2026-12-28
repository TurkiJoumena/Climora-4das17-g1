// LocalisationClient.java  (MS5 -> MS1)
package com.climora.previsions.client;

import com.climora.previsions.client.dto.VilleDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "${climora.services.localisation:localisation-service}")
public interface LocalisationClient {
    @GetMapping("/api/villes/{id}")
    VilleDto getVille(@PathVariable("id") Long id);
}
