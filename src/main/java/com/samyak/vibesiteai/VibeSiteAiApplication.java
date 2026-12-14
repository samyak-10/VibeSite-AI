package com.samyak.vibesiteai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VibeSiteAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(VibeSiteAiApplication.class, args);
	}
}