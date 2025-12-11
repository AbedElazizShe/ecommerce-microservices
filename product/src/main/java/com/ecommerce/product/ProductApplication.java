package com.ecommerce.product;

import org.modelmapper.ModelMapper;
import org.modelmapper.record.RecordModule;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductApplication {

    @Bean
    ModelMapper modelMapper() {
        return new ModelMapper().registerModule(new RecordModule());
    }

	public static void main(String[] args) {
		SpringApplication.run(ProductApplication.class, args);
	}

}
