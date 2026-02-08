package com.project.tradesignal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TradesignalApplication {

	public static void main(String[] args) {
		SpringApplication.run(TradesignalApplication.class, args);
	}

}
