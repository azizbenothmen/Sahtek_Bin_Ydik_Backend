package com.graphql.graphql_dashboard.graphql;

import java.util.List;
import java.util.Map;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import com.graphql.graphql_dashboard.model.Alerte;
import com.graphql.graphql_dashboard.model.ConstanteVitale;
import com.graphql.graphql_dashboard.model.FicheIntervention;
import com.graphql.graphql_dashboard.model.Patient;
import com.graphql.graphql_dashboard.model.PatientFilter;
import com.graphql.graphql_dashboard.client.OrchestratorClient;
import com.graphql.graphql_dashboard.model.Traitement;
import com.graphql.graphql_dashboard.service.DonneesMedicales;

/**
 * Resolvers du tableau de bord medical (Service 3)
 *
 * Les champs scalaires de Patient (nom, age...) sont mappes automatiquement depuis le record. Seuls les champs imbriques
  (constantes, alertes, traitements) et les queries racines ont
 * besoin d'une methode ici.
 */
@Controller
public class DashboardResolver {

	private final DonneesMedicales donnees;
	private final OrchestratorClient orchestrator;

	public DashboardResolver(DonneesMedicales donnees, OrchestratorClient orchestrator) {
		this.donnees = donnees;
		this.orchestrator = orchestrator;
	}

	// ---------- Queries racines ----------

	@QueryMapping
	public Patient patient(@Argument String id) {
		return donnees.patient(id).orElse(null);
	}

	@QueryMapping
	public List<Patient> patients(@Argument PatientFilter filter) {
		return donnees.patients(filter);
	}

	/**
	 * Fiche consolidee. Les donnees cliniques viennent du dataset local ;
	 * les resultats inter-services (couverture CNAM via SOAP, RDV d'urgence
	 * via REST) sont recuperes aupres de l'orchestrateur. Valeurs de repli
	 * si l'orchestrateur ne repond pas (mode degrade).
	 */
	@QueryMapping
	public FicheIntervention ficheIntervention(@Argument String alerteId) {
		return donnees.alerteAvecPatient(alerteId)
				.map(e -> nouvelleFiche(e, alerteId))
				.orElse(null);
	}

	private FicheIntervention nouvelleFiche(Map.Entry<Patient, Alerte> e, String alerteId) {
		Patient p = e.getKey();
		Alerte a = e.getValue();
		// resultats reels du workflow si l'orchestrateur l'a deja traitee
		var recap = orchestrator.workflowPourAlerte(alerteId).orElse(null);
		return new FicheIntervention(
				"FICHE-" + a.id(),
				p,
				a,
				recap != null ? Boolean.TRUE.equals(recap.assuranceValide()) : true,   // repli si indisponible
				recap != null ? recap.tauxRemboursement() : 80,
				recap != null ? recap.rendezVousUrgence() : "RDV-URG-" + a.id(),
				a.date());
	}

	// ---------- Champs imbriques de Patient ----------

	@SchemaMapping(typeName = "Patient", field = "constantes")
	public List<ConstanteVitale> constantes(Patient patient, @Argument int limit) {
		return donnees.constantes(patient.id(), limit);
	}

	@SchemaMapping(typeName = "Patient", field = "alertes")
	public List<Alerte> alertes(Patient patient, @Argument int limit) {
		return donnees.alertes(patient.id(), limit);
	}

	@SchemaMapping(typeName = "Patient", field = "traitements")
	public List<Traitement> traitements(Patient patient) {
		return donnees.traitements(patient.id());
	}
}
