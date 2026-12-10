package com.orchestrator.orchestrator.client;

import com.orchestrator.orchestrator.config.OrchestratorProperties;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class GraphqlDashboardClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(8);

    private static final String PATIENT_QUERY = """
            query PatientClinicalContext($patientId: String!) {
              patient(id: $patientId) {
                id
                nom
                prenom
                age
                service
                pathologie
                niveauRisque
                constantes(limit: 3) {
                  frequenceCardiaque
                  spo2
                  temperature
                  date
                }
                traitements {
                  medicament
                  posologie
                }
              }
            }
            """;

    private final WebClient webClient;

    public GraphqlDashboardClient(WebClient.Builder builder, OrchestratorProperties properties) {
        this.webClient = builder.baseUrl(properties.getServices().getGraphql().getUrl()).build();
    }

    public record ConstanteDto(int frequenceCardiaque, int spo2, double temperature, String date) {
    }

    public record TraitementDto(String medicament, String posologie) {
    }

    public record PatientClinicalData(
            String id,
            String nom,
            String prenom,
            int age,
            String service,
            String pathologie,
            String niveauRisque,
            List<ConstanteDto> constantes,
            List<TraitementDto> traitements
    ) {
    }

    public record GraphqlDataWrapper(PatientClinicalData patient) {
    }

    public record GraphqlResponse(GraphqlDataWrapper data) {
    }

    public PatientClinicalData fetchPatientClinicalContext(String patientId) {
        Map<String, Object> body = Map.of(
                "query", PATIENT_QUERY,
                "variables", Map.of("patientId", patientId)
        );
        GraphqlResponse response = webClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(GraphqlResponse.class)
                .block(TIMEOUT);
        return (response != null && response.data() != null) ? response.data().patient() : null;
    }
}
