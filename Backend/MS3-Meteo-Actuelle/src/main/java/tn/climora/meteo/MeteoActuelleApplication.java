package tn.climora.meteo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MeteoActuelleApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeteoActuelleApplication.class, args);
    }
}