package com.pichincha.cuenta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class JlMsaCuentaApplication {

	public static void main(String[] args) {
		SpringApplication.run(JlMsaCuentaApplication.class, args);
	}

}
