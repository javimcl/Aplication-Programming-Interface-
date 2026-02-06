package com.pichincha.cliente;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = {
        "spring.cloud.openfeign.client.config.default.url=http://localhost:8082",
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.cloud.openfeign.circuitbreaker.enabled=false"
})
class JlMsaClienteApplicationTests {

	@Test
	void contextLoads() {
		// Test de contexto Spring Boot - verifica que el contexto se carga correctamente
	}

}


