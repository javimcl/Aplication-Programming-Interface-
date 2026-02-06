package com.pichincha.cuenta;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
	"spring.cloud.openfeign.client.config.default.url=http://localhost:8081"
})
class JlMsaCuentaApplicationTests {

	@Test
	void contextLoads() {
	}

}
