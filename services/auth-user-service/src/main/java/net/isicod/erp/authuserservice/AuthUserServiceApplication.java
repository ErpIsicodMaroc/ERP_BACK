package net.isicod.erp.authuserservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {
		"net.isicod.erp.authuserservice",
		"ma.erp.commons.audit"
})
public class AuthUserServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(AuthUserServiceApplication.class, args);
	}
}
