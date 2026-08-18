package com.kemsoftware.economiza_alagoas_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling // liga o agendador
public class EconomizaAlagoasApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(EconomizaAlagoasApiApplication.class, args);
	}

}
