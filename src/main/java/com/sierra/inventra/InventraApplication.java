package com.sierra.inventra;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventraApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventraApplication.class, args);
	}


	//Configure the modelmapper
	@Bean
	public ModelMapper modelMapper() {
		return new ModelMapper();
	}

}
