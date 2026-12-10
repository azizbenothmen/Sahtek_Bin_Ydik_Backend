package com.graphql.graphql_dashboard.client;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Client REST vers l'orchestrateur (port 8006) pour recuperer les vrais
 * resultats du workflow (SOAP CNAM + intervention REST) au lieu des valeurs
 * de repli de {@code ficheIntervention}.
 *
 * En cas d'orchestrateur indisponible (timeout/refus), on rend Optional.empty :
 * le resolver appliquera alors ses valeurs de repli (mode degrade).
 */
@Component
public class OrchestratorClient {

	private static final Logger log = LoggerFactory.getLogger(OrchestratorClient.class);
	private static final Duration TIMEOUT = Duration.ofSeconds(3);

	/** Vue minimale d'un workflow de l'orchestrateur (champs utiles a la fiche). */
	public record WorkflowRecap(
			String workflowId,
			String alertId,
			String patientId,
			String alertType,
			String severity,
			String status,
			Boolean assuranceValide,
			Integer tauxRemboursement,
			String motifRefus,
			String numeroFeuilleDeSoins,
			String interventionId,
			String typeIntervention,
			String rendezVousUrgence,
			String patientNomComplet,
			String serviceHospitalier,
			String pathologie,
			String consolidatedSummary) {
	}

	private final RestClient restClient;

	public OrchestratorClient(org.springframework.core.env.Environment env) {
		String baseUrl = env.getProperty("dashboard.orchestrator.url", "http://localhost:8006");
		// timeout court : la fiche doit rester consultable meme sans orchestrateur
		this.restClient = RestClient.builder()
				.baseUrl(baseUrl)
				.requestFactory(timeoutFactory())
				.build();
	}

	private static org.springframework.http.client.ClientHttpRequestFactory timeoutFactory() {
		var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
		factory.setConnectTimeout((int) TIMEOUT.toMillis());
		factory.setReadTimeout((int) TIMEOUT.toMillis());
		return factory;
	}

	/**
	 * Retrouve le workflow consolide correspondant a une alerte (recherche par
	 * alertId parmi les workflows de l'orchestrateur).
	 */
	public Optional<WorkflowRecap> workflowPourAlerte(String alerteId) {
		try {
			List<WorkflowRecap> workflows = restClient.get()
					.uri("/api/v1/workflows")
					.retrieve()
					.body(new org.springframework.core.ParameterizedTypeReference<List<WorkflowRecap>>() {
					});
			if (workflows == null) {
				return Optional.empty();
			}
			return workflows.stream()
					.filter(w -> alerteId.equals(w.alertId()))
					.findFirst();
		} catch (RestClientException ex) {
			log.warn("Orchestrateur indisponible ({}) : valeurs de repli pour la fiche de l'alerte {}",
					ex.getMessage(), alerteId);
			return Optional.empty();
		}
	}
}