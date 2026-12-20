// SourcesClient.java  (MS5 -> MS2)
package com.climora.previsions.client;

import com.climora.previsions.client.dto.SourceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "${climora.services.sources:sources-service}")
public interface SourcesClient {
    @GetMapping("/api/sources/active")
    SourceDto getSourceActive(@RequestParam("type") String type);
}
