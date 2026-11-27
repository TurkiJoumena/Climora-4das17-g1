package tn.climora.stationssources;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class Ms2StationsSourcesApplication {

    public static void main(String[] args) {
        SpringApplication.run(Ms2StationsSourcesApplication.class, args);
    }
}
