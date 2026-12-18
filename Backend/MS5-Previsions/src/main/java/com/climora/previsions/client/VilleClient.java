
package com.climora.previsions.client;

import com.climora.previsions.web.dto.VilleDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms1-localisation")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDTO getVilleById(@PathVariable("id") Long id);
}
