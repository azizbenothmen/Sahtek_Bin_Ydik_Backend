package com.grpc.grpc_telemetry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test de contexte : demarre l'application complete.
 * Ports aleatoires (gRPC et HTTP) pour ne pas entrer en conflit avec une
 * instance deja lancee (spring-boot:run) sur 8005/8007.
 */
@SpringBootTest(properties = {
		"spring.grpc.server.port=0",
		"server.port=0"
})
class GrpcTelemetryApplicationTests {

	@Test
	void contextLoads() {
	}

}
