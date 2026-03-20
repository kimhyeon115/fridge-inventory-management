package com.hyeon.fridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class FridgeInventoryManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(FridgeInventoryManagementApplication.class, args);
	}

}
