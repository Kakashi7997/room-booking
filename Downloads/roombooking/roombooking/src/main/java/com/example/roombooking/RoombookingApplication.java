package com.example.roombooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RoombookingApplication {

	public static void main(String[] args) {
		SpringApplication.run(RoombookingApplication.class, args);
	}

}
