package com.project.test.simpleProduct;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SimpleProductApplication {

	public static void main(String[] args) {
		System.setProperty("log.name","simple-product");
        SpringApplication.run(SimpleProductApplication.class, args);
	}

}
