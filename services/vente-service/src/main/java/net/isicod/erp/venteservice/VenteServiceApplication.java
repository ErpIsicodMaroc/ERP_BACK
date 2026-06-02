package net.isicod.erp.venteservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class VenteServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VenteServiceApplication.class, args);
	}

}
