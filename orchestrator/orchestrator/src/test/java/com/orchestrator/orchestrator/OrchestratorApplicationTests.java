package com.orchestrator.orchestrator;

import com.orchestrator.orchestrator.client.GatewayNotificationClient;
import com.orchestrator.orchestrator.dto.IncidentWorkflowResponse;
import com.orchestrator.orchestrator.model.Severity;
import com.orchestrator.orchestrator.model.incidentStatus;
import com.orchestrator.orchestrator.model.workflowStep;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.reactive.function.client.WebClient;
import tn.smarthealth.gateway.grpc.BroadcastAck;
import tn.smarthealth.gateway.grpc.IncidentReportNotification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "orchestrator.services.telemetry.auto-subscribe=false",
                "spring.grpc.server.port=0"
        }
)
class OrchestratorApplicationTests {

    private static HttpServer soapMock;
    private static HttpServer restMock;
    private static HttpServer graphqlMock;
    private static final List<IncidentReportNotification> capturedNotifications = new ArrayList<>();

    @LocalServerPort
    private int port;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @TestConfiguration
    static class MockGatewayConfig {
        @Bean
        @Primary
        GatewayNotificationClient mockGatewayClient(com.orchestrator.orchestrator.config.OrchestratorProperties props) {
            return new GatewayNotificationClient(props) {
                @Override
                public BroadcastAck publishReport(IncidentReportNotification notification) {
                    capturedNotifications.add(notification);
                    return BroadcastAck.newBuilder()
                            .setDelivered(true)
                            .setActiveClients(1)
                            .build();
                }
            };
        }
    }

    @DynamicPropertySource
    static void registerMockServices(DynamicPropertyRegistry registry) throws IOException {
        soapMock = startSoapMock();
        restMock = startRestMock();
        graphqlMock = startGraphqlMock();

        registry.add("orchestrator.services.soap.url",
                () -> "http://localhost:" + soapMock.getAddress().getPort() + "/ws/dossier-patient");
        registry.add("orchestrator.services.rest.url",
                () -> "http://localhost:" + restMock.getAddress().getPort());
        registry.add("orchestrator.services.graphql.url",
                () -> "http://localhost:" + graphqlMock.getAddress().getPort() + "/graphql");
    }

    @AfterAll
    static void stopMocks() {
        if (soapMock != null) soapMock.stop(0);
        if (restMock != null) restMock.stop(0);
        if (graphqlMock != null) graphqlMock.stop(0);
    }

    @BeforeEach
    void resetCaptured() {
        capturedNotifications.clear();
    }

    private static HttpServer startSoapMock() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/ws/dossier-patient", exchange -> {
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String responseXml;
            if (requestBody.contains("EmettreFeuilleDeSoinsRequest")) {
                responseXml = """
                        <SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
                          <SOAP-ENV:Body>
                            <tns:EmettreFeuilleDeSoinsResponse xmlns:tns="http://smarthealth.example.com/dossierpatient">
                              <tns:feuille>
                                <tns:numeroFeuille>FS-2026-0001</tns:numeroFeuille>
                              </tns:feuille>
                            </tns:EmettreFeuilleDeSoinsResponse>
                          </SOAP-ENV:Body>
                        </SOAP-ENV:Envelope>
                        """;
            } else {
                boolean expired = requestBody.contains("P-0004");
                responseXml = """
                        <SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
                          <SOAP-ENV:Body>
                            <tns:VerifierDroitsCNAMResponse xmlns:tns="http://smarthealth.example.com/dossierpatient">
                              <tns:patient>
                                <tns:identifiant>P-0001</tns:identifiant>
                                <tns:nom>Ben Salah</tns:nom>
                                <tns:prenom>Amira</tns:prenom>
                              </tns:patient>
                              <tns:droitsValides>%s</tns:droitsValides>
                              %s
                            </tns:VerifierDroitsCNAMResponse>
                          </SOAP-ENV:Body>
                        </SOAP-ENV:Envelope>
                        """.formatted(
                        !expired,
                        expired
                                ? "<tns:motifRefus>Droits expire aupres de la CNAM</tns:motifRefus>"
                                : "<tns:tauxRemboursement>80</tns:tauxRemboursement>");
            }
            byte[] bytes = responseXml.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/xml; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        return server;
    }

    private static HttpServer startRestMock() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/v1/patients/", exchange -> {
            byte[] bytes = """
                    {"idPatient":"P-0001","nom":"Ben Salah","prenom":"Amira","telephone":"+21620123456","email":"amira@example.tn","adresse":"12 rue de la Liberte, Tunis"}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.createContext("/api/v1/interventions", exchange -> {
            String req = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            boolean isConsult = req.contains("CONSULTATION_URGENCE");
            String body = isConsult
                    ? """
                      {"id":10,"idPatient":"P-0002","typeIntervention":"CONSULTATION_URGENCE","niveauGravite":"WARNING","statut":"EN_COURS","idRendezVous":42,"dateCreation":"2026-12-10T21:00:00Z"}
                      """
                    : """
                      {"id":11,"idPatient":"P-0001","typeIntervention":"AMBULANCE","niveauGravite":"CRITICAL","statut":"EN_COURS","idRendezVous":null,"dateCreation":"2026-12-10T21:00:00Z"}
                      """;
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        return server;
    }

    private static HttpServer startGraphqlMock() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/graphql", exchange -> {
            byte[] bytes = """
                    {
                      "data": {
                        "patient": {
                          "id": "P-0001",
                          "nom": "Ben Salah",
                          "prenom": "Amira",
                          "age": 67,
                          "service": "Cardiologie",
                          "pathologie": "Insuffisance cardiaque",
                          "niveauRisque": "HIGH",
                          "constantes": [{"frequenceCardiaque":152,"spo2":86,"temperature":39.8,"date":"2026-11-25T10:30:00Z"}],
                          "traitements": [{"medicament":"Furosemide","posologie":"40 mg"}]
                        }
                      }
                    }
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        return server;
    }

    @Test
    void fullWorkflowExecutesSoapRestGraphqlGatewayAndDeduplicates() {
        WebClient client = webClientBuilder.baseUrl("http://localhost:" + port).build();

        String triggerJson = """
                {
                  "patientId": "P-0001",
                  "alertType": "TACHYCARDIE",
                  "severity": "CRITICAL",
                  "message": "Frequence cardiaque critique : 152 bpm"
                }
                """;

        IncidentWorkflowResponse first = client.post()
                .uri("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(triggerJson)
                .retrieve()
                .bodyToMono(IncidentWorkflowResponse.class)
                .block();

        assertNotNull(first);
        assertFalse(first.deduplicated());
        assertEquals(incidentStatus.COMPLETED, first.status());
        assertEquals(workflowStep.FINISHED, first.currentStep());
        assertEquals(Boolean.TRUE, first.assuranceValide());
        assertEquals(80, first.tauxRemboursement());
        assertEquals("FS-2026-0001", first.numeroFeuilleDeSoins());
        assertEquals("AMBULANCE", first.typeIntervention());
        assertEquals("AMBULANCE-11", first.rendezVousUrgence());
        assertEquals("Cardiologie", first.serviceHospitalier());
        assertEquals("Insuffisance cardiaque", first.pathologie());
        assertEquals(1, capturedNotifications.size());

        // Deuxieme alerte identique dans la fenetre de deduplication
        IncidentWorkflowResponse duplicate = client.post()
                .uri("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(triggerJson)
                .retrieve()
                .bodyToMono(IncidentWorkflowResponse.class)
                .block();

        assertNotNull(duplicate);
        assertTrue(duplicate.deduplicated());
        assertEquals(first.incidentId(), duplicate.incidentId());
        assertEquals(2, duplicate.alertCount());
        assertEquals(1, capturedNotifications.size());
    }

    @Test
    void warningAlertBooksEmergencyConsultationAndExpiredCnamStillProceeds() {
        WebClient client = webClientBuilder.baseUrl("http://localhost:" + port).build();

        String warningJson = """
                {
                  "patientId": "P-0004",
                  "alertType": "HYPOXIE",
                  "severity": "WARNING",
                  "message": "SpO2 basse : 92%"
                }
                """;

        IncidentWorkflowResponse resp = client.post()
                .uri("/api/v1/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(warningJson)
                .retrieve()
                .bodyToMono(IncidentWorkflowResponse.class)
                .block();

        assertNotNull(resp);
        assertEquals(incidentStatus.COMPLETED, resp.status());
        assertEquals(Boolean.FALSE, resp.assuranceValide());
        assertEquals(0, resp.tauxRemboursement());
        assertNotNull(resp.motifRefus());
        assertEquals("CONSULTATION_URGENCE", resp.typeIntervention());
        assertEquals("RDV-42", resp.rendezVousUrgence());
        assertEquals(1, capturedNotifications.size());
    }
}
