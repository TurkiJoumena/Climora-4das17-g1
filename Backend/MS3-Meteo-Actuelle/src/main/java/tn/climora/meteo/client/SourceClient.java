
package tn.climora.meteo.client;

import tn.climora.meteo.dto.SourceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "MS2-Stations-Sources",
        contextId = "sourceClient"
)
public interface SourceClient {

    @GetMapping("/api/sources/active")
    SourceDTO getActiveSource(
            @RequestParam("type") String type
    );

    @GetMapping("/api/sources")
    List<SourceDTO> getSources();
}
