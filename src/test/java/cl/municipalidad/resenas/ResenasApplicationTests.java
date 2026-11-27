package cl.municipalidad.resenas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = cl.municipalidad.reseñas.ResenasApplication.class,
        properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
class ResenasApplicationTests {

	@Test
	void contextLoads() {
	}

}
