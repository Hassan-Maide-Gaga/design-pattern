package com.badwallet.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BadWalletApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(BadWalletApiApplication.class, args);
	}
}