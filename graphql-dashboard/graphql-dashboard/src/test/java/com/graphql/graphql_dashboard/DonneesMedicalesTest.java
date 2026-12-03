package com.graphql.graphql_dashboard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.graphql.graphql_dashboard.model.RiskLevel;
import com.graphql.graphql_dashboard.model.PatientFilter;
import com.graphql.graphql_dashboard.service.DonneesMedicales;

class DonneesMedicalesTest {

	private final DonneesMedicales donnees = new DonneesMedicales();

	@Test
	void patient_inconnu_renvide_vide() {
		assertThat(donnees.patient("P-9999")).isEmpty();
	}

	@Test
	void filtres_service_et_risque() {
		assertThat(donnees.patients(new PatientFilter("Cardiologie", null, null)))
				.extracting(p -> p.id()).containsExactly("P-0001", "P-0003");
		assertThat(donnees.patients(new PatientFilter(null, null, RiskLevel.HIGH)))
				.extracting(p -> p.id()).containsExactly("P-0001");
	}

	@Test
	void constantes_triees_par_date_desc_et_limitees() {
		var c = donnees.constantes("P-0001", 2);
		assertThat(c).hasSize(2);
		assertThat(c.get(0).date()).isGreaterThan(c.get(1).date());
	}

	@Test
	void ficheIntervention_connue_trouve_patient_et_alerte() {
		var entree = donnees.alerteAvecPatient("A-0001");
		assertThat(entree).isPresent();
		assertThat(entree.get().getKey().id()).isEqualTo("P-0001");
		assertThat(entree.get().getValue().type()).isEqualTo("TACHYCARDIE");
	}

	@Test
	void ficheIntervention_inconnue_renvide_vide() {
		assertThat(donnees.alerteAvecPatient("A-XXXX")).isEmpty();
	}
}
