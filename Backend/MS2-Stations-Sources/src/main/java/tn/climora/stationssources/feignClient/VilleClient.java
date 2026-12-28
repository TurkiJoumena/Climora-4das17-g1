package tn.climora.stationssources.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.climora.stationssources.web.dto.VilleDto;

// appel de ms1 par son nom dans eureka, sans url ni port
@FeignClient(name = "ms1-localisation")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDto findById(@PathVariable("id") Long id);
}