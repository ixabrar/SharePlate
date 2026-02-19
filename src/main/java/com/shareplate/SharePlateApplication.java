package com.shareplate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SharePlateApplication {
	public static void main(String[] args) {
		SpringApplication.run(SharePlateApplication.class, args);
		System.out.println("🚀 SharePlate Backend Started Successfully!");
		System.out.println("📝 H2 Console: http://localhost:8080/h2-console");
		System.out.println("🔗 API Base URL: http://localhost:8080/api");
	}
}