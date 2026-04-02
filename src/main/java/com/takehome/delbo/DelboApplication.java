package com.takehome.delbo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan( basePackages = { "com.takehome.delbo.spi.rating.repository.entity" } )
public class DelboApplication {

	public static void main( String[] args ) {
		SpringApplication.run( DelboApplication.class, args );
	}

}
