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

	public DashboardResolver(DonneesMedicales donnees) {
		this.donnees = donnees;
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
	 * Fiche consolidee. Phase 1 : tout vient des donnees locales ;
	 * Phase 2 : l'orchestrator remplira couverture/taux (SOAP) et le
	 * creneau d'urgence (REST). Valeurs de repli en attendant.
	 */
	@QueryMapping
	public FicheIntervention ficheIntervention(@Argument String alerteId) {
		return donnees.alerteAvecPatient(alerteId)
				.map(e -> nouvelleFiche(e))
				.orElse(null);
	}

	private FicheIntervention nouvelleFiche(Map.Entry<Patient, Alerte> e) {
		Patient p = e.getKey();
		Alerte a = e.getValue();
		return new FicheIntervention(
				"FICHE-" + a.id(),
				p,
				a,
				true,                                  // repli : couverture présumée OK (→ SOAP Phase 2)
				80,                                    // repli : taux 80 % (→ SOAP Phase 2)
				"RDV-URG-" + a.id(),                   // repli : placeholder (→ REST Phase 2)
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
