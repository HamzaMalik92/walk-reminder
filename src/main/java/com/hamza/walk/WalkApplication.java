package com.hamza.walk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WalkApplication {

	public static void main(String[] args) {
		// Must be set before Spring starts: AWT tray notifications need a non-headless JVM,
		// and spring.main.headless cannot override an already-set system property
		// (Gradle's bootRun sets java.awt.headless=true).
		System.setProperty("java.awt.headless", "false");
		SpringApplication.run(WalkApplication.class, args);
	}

}
