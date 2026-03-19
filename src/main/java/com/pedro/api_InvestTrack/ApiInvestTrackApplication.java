package com.pedro.api_InvestTrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ApiInvestTrackApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiInvestTrackApplication.class, args);
	}

}
