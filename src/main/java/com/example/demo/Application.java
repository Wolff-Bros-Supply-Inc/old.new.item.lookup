package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class Application extends SpringBootServletInitializer{

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Override
	protected SpringApplicationBuilder configure (SpringApplicationBuilder application) {
		return application.sources(Application.class);
	}

	// Waits until Spring Boot is fully ready and then it calls the openBrowser method
	@EventListener(ApplicationReadyEvent.class)
	public void openBrowserAfterStartup() {
		openBrowser("http://localhost:8080/");
	}

	// Determines what OS is being used and opens a the browser in a specific way based on that
	@SuppressWarnings("deprecation")
	private static void openBrowser(String url) {
		String os = System.getProperty("os.name").toLowerCase();
		try {
			if (os.contains("win")) {
				Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
			} else if (os.contains("mac")) {
				Runtime.getRuntime().exec("open " + url);
			} else if (os.contains("nix") || os.contains("nux")) {
				Runtime.getRuntime().exec("xdg-open " + url);
			} else {
				System.out.println("Cannot open browser automatically. Open manually: " + url);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}	
}
