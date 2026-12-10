package com.orchestrator.orchestrator.client;

import com.orchestrator.orchestrator.config.OrchestratorProperties;
import com.orchestrator.orchestrator.model.Severity;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class RestPortalClient {

    private static final Logger log = LoggerFactory.getLogger(RestPortalClient.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(8);

    private final WebClient webClient;

    public RestPortalClient(WebClient.Builder builder, OrchestratorProperties properties) {
        this.webClient = builder.baseUrl(properties.getServices().getRest().getUrl()).build();
    }

    public record PatientProfile(
            String idPatient,
            String nom,
            String prenom,
            String telephone,
            String email,
            String adresse
    ) {
    }

    public record InterventionRequest(
            String idPatient,
            String typeIntervention,
            String niveauGravite,
            String motif,
            String adresseIntervention
    ) {
    }

    public record InterventionResponse(
            Long id,
            String idPatient,
            String typeIntervention,
            String niveauGravite,
            String statut,
            Long idRendezVous,
            String dateCreation
    ) {
    }

    public PatientProfile fetchPatientProfile(String patientId) {
        try {
            return webClient.get()
                    .uri("/api/v1/patients/{id}", patientId)
                    .retrieve()
                    .bodyToMono(PatientProfile.class)
                    .block(TIMEOUT);
        } catch (Exception ex) {
            log.warn("Consultation profil REST echouee pour {}: {}", patientId, ex.getMessage());
            return null;
        }
    }

    public InterventionResponse dispatchEmergency(
            String patientId,
            Severity severity,
            String alertType,
            String message
    ) {
        PatientProfile profile = fetchPatientProfile(patientId);
        String address = (profile != null && profile.adresse() != null && !profile.adresse().isBlank())
                ? profile.adresse()
                : "Domicile patient " + patientId;

        String motif = alertType + (message != null && !message.isBlank() ? " - " + message : "");
        String requestedType = (severity == Severity.CRITICAL) ? "AMBULANCE" : "CONSULTATION_URGENCE";

        try {
            return postIntervention(new InterventionRequest(
                    patientId,
                    requestedType,
                    severity.name(),
                    motif,
                    "AMBULANCE".equals(requestedType) ? address : null
            ));
        } catch (WebClientResponseException ex) {
            if ("CONSULTATION_URGENCE".equals(requestedType) && ex.getStatusCode() == HttpStatus.CONFLICT) {
                log.warn("Aucun creneau libre pour consultation d'urgence ({}), bascule vers AMBULANCE", patientId);
                return postIntervention(new InterventionRequest(
                        patientId,
                        "AMBULANCE",
                        severity.name(),
                        motif + " (repli ambulance: aucun creneau libre)",
                        address
                ));
            }
            throw ex;
        }
    }

    private InterventionResponse postIntervention(InterventionRequest request) {
        return webClient.post()
                .uri("/api/v1/interventions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(InterventionResponse.class)
                .block(TIMEOUT);
    }
}
