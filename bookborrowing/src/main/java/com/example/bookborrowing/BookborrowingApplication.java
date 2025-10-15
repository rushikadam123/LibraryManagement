package com.example.bookborrowing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class BookborrowingApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookborrowingApplication.class, args);
	}

}
