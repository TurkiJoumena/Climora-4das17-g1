package tn.climora.ms1localisation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class Ms1LocalisationApplication {

	public static void main(String[] args) {
		SpringApplication.run(Ms1LocalisationApplication.class, args);
	}

}
