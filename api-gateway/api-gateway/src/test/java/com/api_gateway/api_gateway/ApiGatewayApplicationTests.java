package com.api_gateway.api_gateway;

import com.api_gateway.api_gateway.grpc.GatewayNotificationGrpcService;
import com.api_gateway.api_gateway.realtime.SseNotificationHub;
import com.sun.net.httpserver.HttpServer;
import io.grpc.stub.StreamObserver;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tn.smarthealth.gateway.grpc.BroadcastAck;
import tn.smarthealth.gateway.grpc.IncidentReportNotification;
import tn.smarthealth.gateway.grpc.IncidentSeverity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.grpc.server.port=0"
)
class ApiGatewayApplicationTests {

    private static HttpServer restMock;
    private static HttpServer graphqlMock;
    private static HttpServer orchestratorMock;

    @LocalServerPort
    private int port;

    @Autowired
    private SseNotificationHub sseHub;

    @Autowired
    private GatewayNotificationGrpcService grpcService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @DynamicPropertySource
    static void registerDownstreamUrls(DynamicPropertyRegistry registry) throws IOException {
        restMock = startMockServer("rest-portal");
        graphqlMock = startMockServer("graphql-dashboard");
        orchestratorMock = startMockServer("orchestrator");

        registry.add("gateway.services.rest-portal-url", () -> "http://localhost:" + restMock.getAddress().getPort());
        registry.add("gateway.services.graphql-dashboard-url", () -> "http://localhost:" + graphqlMock.getAddress().getPort());
        registry.add("gateway.services.orchestrator-url", () -> "http://localhost:" + orchestratorMock.getAddress().getPort());
    }

    @AfterAll
    static void stopMocks() {
        if (restMock != null) restMock.stop(0);
        if (graphqlMock != null) graphqlMock.stop(0);
        if (orchestratorMock != null) orchestratorMock.stop(0);
    }

    private static HttpServer startMockServer(String serviceName) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            byte[] body = ("{\"service\":\"" + serviceName + "\",\"path\":\"" + exchange.getRequestURI().getPath() + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        });
        server.start();
        return server;
    }

    @Test
    void contextLoadsAndRoutesMetadataAvailable() throws Exception {
        HttpResponse<String> response = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/gateway/routes"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("rest-patient-portal"));
        assertTrue(response.body().contains("graphql-dashboard"));
        assertTrue(response.body().contains("orchestrator"));
        assertTrue(response.headers().firstValue("X-Correlation-Id").isPresent());
    }

    @Test
    void routesRequestsToRestGraphqlAndOrchestrator() throws Exception {
        HttpResponse<String> restResp = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/praticiens"))
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, restResp.statusCode());
        assertTrue(restResp.body().contains("\"service\":\"rest-portal\""));
        assertTrue(restResp.body().contains("\"path\":\"/api/v1/praticiens\""));

        HttpResponse<String> restPrefixed = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/rest/api/v1/creneaux"))
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, restPrefixed.statusCode());
        assertTrue(restPrefixed.body().contains("\"path\":\"/api/v1/creneaux\""));

        HttpResponse<String> graphqlResp = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/graphql"))
                        .POST(HttpRequest.BodyPublishers.ofString("{\"query\":\"{ patients { id } }\"}"))
                        .header("Content-Type", "application/json")
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, graphqlResp.statusCode());
        assertTrue(graphqlResp.body().contains("\"service\":\"graphql-dashboard\""));

        HttpResponse<String> orchResp = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/incidents"))
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, orchResp.statusCode());
        assertTrue(orchResp.body().contains("\"service\":\"orchestrator\""));
    }

    @Test
    void broadcastNotificationUpdatesRecentAndStreamsOverSse() throws Exception {
        CompletableFuture<List<String>> sseLinesFuture = CompletableFuture.supplyAsync(() -> {
            List<String> lines = new ArrayList<>();
            try {
                HttpResponse<java.io.InputStream> streamResp = httpClient.send(
                        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/notifications/stream?patientId=10000001"))
                                .GET().build(),
                        HttpResponse.BodyHandlers.ofInputStream()
                );
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(streamResp.body(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        lines.add(line);
                        if (lines.stream().anyMatch(l -> l.contains("INC-101"))) {
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return lines;
        });

        long deadline = System.currentTimeMillis() + 5000;
        while (sseHub.getActiveClientCount() == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }

        String payload = """
                {
                  "incidentId": "INC-101",
                  "patientId": "10000001",
                  "alertId": "A-101",
                  "alertType": "TACHYCARDIE",
                  "severity": "CRITICAL",
                  "status": "COMPLETED",
                  "step": "REPORT_BROADCAST",
                  "assuranceValide": true,
                  "tauxRemboursement": 80,
                  "interventionId": "INT-55",
                  "rendezVousUrgence": "RDV-URG-55",
                  "message": "Intervention urgence declenchee"
                }
                """;

        HttpResponse<String> broadcastResp = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/notifications/broadcast"))
                        .POST(HttpRequest.BodyPublishers.ofString(payload))
                        .header("Content-Type", "application/json")
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, broadcastResp.statusCode());
        assertTrue(broadcastResp.body().contains("\"delivered\":true"));

        List<String> sseLines = sseLinesFuture.get(5, TimeUnit.SECONDS);
        assertTrue(sseLines.stream().anyMatch(l -> l.contains("connected")));
        assertTrue(sseLines.stream().anyMatch(l -> l.contains("INC-101")));

        HttpResponse<String> recentResp = httpClient.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/notifications/recent?patientId=10000001"))
                        .GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, recentResp.statusCode());
        assertTrue(recentResp.body().contains("INC-101"));
    }

    @Test
    void grpcPublishIncidentReportForwardsToSseHub() {
        IncidentReportNotification grpcNotification = IncidentReportNotification.newBuilder()
                .setIncidentId("INC-GRPC-202")
                .setPatientId("10000002")
                .setAlertId("A-202")
                .setAlertType("HYPOXIE")
                .setSeverity(IncidentSeverity.CRITICAL)
                .setStatus("COMPLETED")
                .setStep("REPORT_BROADCAST")
                .setAssuranceValide(true)
                .setTauxRemboursement(100)
                .setMessage("Notification via gRPC")
                .build();

        List<BroadcastAck> responses = new ArrayList<>();
        grpcService.publishIncidentReport(grpcNotification, new StreamObserver<>() {
            @Override
            public void onNext(BroadcastAck value) {
                responses.add(value);
            }

            @Override
            public void onError(Throwable t) {
                throw new AssertionError("Erreur gRPC inattendue", t);
            }

            @Override
            public void onCompleted() {
            }
        });

        assertEquals(1, responses.size());
        assertTrue(responses.getFirst().getDelivered());
        assertFalse(sseHub.getRecent("10000002").isEmpty());
        assertNotNull(sseHub.getRecent("10000002").getFirst().timestamp());
    }
}
