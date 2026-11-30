package com.climora.alertesnotificationsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient

public class Ms4AlertesNotificationsApplication {

    public static void main(String[] args) {
        SpringApplication.run(Ms4AlertesNotificationsApplication.class, args);
    }

}
