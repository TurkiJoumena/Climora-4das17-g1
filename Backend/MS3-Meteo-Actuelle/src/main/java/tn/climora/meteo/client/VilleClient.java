
package tn.climora.meteo.client;

import tn.climora.meteo.dto.VilleDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "ms1-localisation")
public interface VilleClient {

    @GetMapping("/api/villes/suivies")
    List<VilleDTO> getVillesSuivies();
}
