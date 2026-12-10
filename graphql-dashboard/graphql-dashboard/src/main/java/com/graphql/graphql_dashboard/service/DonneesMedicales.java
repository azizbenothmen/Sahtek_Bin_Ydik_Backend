package com.graphql.graphql_dashboard.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.graphql.graphql_dashboard.model.Alerte;
import com.graphql.graphql_dashboard.model.ConstanteVitale;
import com.graphql.graphql_dashboard.model.Patient;
import com.graphql.graphql_dashboard.model.PatientFilter;
import com.graphql.graphql_dashboard.model.RiskLevel;
import com.graphql.graphql_dashboard.model.Severity;
import com.graphql.graphql_dashboard.model.Traitement;


@Service
public class DonneesMedicales {

	private final Map<String, Patient> patients = new LinkedHashMap<>();
	private final Map<String, List<ConstanteVitale>> constantes = new LinkedHashMap<>();
	private final Map<String, List<Alerte>> alertes = new LinkedHashMap<>();
	private final Map<String, List<Traitement>> traitements = new LinkedHashMap<>();

	public DonneesMedicales() {
		charger();
	}

	public Optional<Patient> patient(String id) {
		return Optional.ofNullable(patients.get(id));
	}

	public List<Patient> patients(PatientFilter filter) {
		return patients.values().stream()
				.filter(p -> filter == null || filter.service() == null
						|| filter.service().equalsIgnoreCase(p.service()))
				.filter(p -> filter == null || filter.pathologie() == null
						|| filter.pathologie().equalsIgnoreCase(p.pathologie()))
				.filter(p -> filter == null || filter.niveauRisque() == null
						|| filter.niveauRisque() == p.niveauRisque())
				.toList();
	}

	/** Dernieres constantes d'abord (date desc), limitees a 'limit'. */
	public List<ConstanteVitale> constantes(String patientId, int limit) {
		return constantes.getOrDefault(patientId, List.of()).stream()
				.sorted(Comparator.comparing(ConstanteVitale::date).reversed())
				.limit(limit)
				.toList();
	}

	public List<Alerte> alertes(String patientId, int limit) {
		return alertes.getOrDefault(patientId, List.of()).stream()
				.sorted(Comparator.comparing(Alerte::date).reversed())
				.limit(limit)
				.toList();
	}

	public List<Traitement> traitements(String patientId) {
		return traitements.getOrDefault(patientId, List.of());
	}

	/** Retrouve (alerte, patient) pour construire la fiche d'intervention. */
	public Optional<Map.Entry<Patient, Alerte>> alerteAvecPatient(String alerteId) {
		for (Patient p : patients.values()) {
			for (Alerte a : alertes.getOrDefault(p.id(), List.of())) {
				if (a.id().equals(alerteId)) {
					return Optional.of(Map.entry(p, a));
				}
			}
		}
		return Optional.empty();
	}

	private void charger() {
		// P-0001 : le patient du capteur Python (Cardiologie, crise recent)
		ajouter(new Patient("P-0001", "Ben Salah", "Amira", 67, "Cardiologie", "Insuffisance cardiaque", RiskLevel.HIGH),
				List.of(
						cv(152, 86, 39.8, "2026-11-25T10:30:00Z"),
						cv(110, 94, 37.8, "2026-11-25T10:29:00Z"),
						cv(78, 98, 37.0, "2026-11-25T10:28:00Z"),
						cv(75, 98, 36.9, "2026-11-25T10:27:00Z")),
				List.of(
						al("A-0001", Severity.CRITICAL, "TACHYCARDIE", "Fréquence cardiaque critique : 152 bpm", "2026-11-25T10:30:00Z"),
						al("A-0002", Severity.CRITICAL, "HYPOXIE", "Saturation en oxygène critique : 86 %", "2026-11-25T10:30:00Z"),
						al("A-0003", Severity.WARNING, "FIEVRE", "Fièvre : 37.8 °C", "2026-11-25T10:29:00Z")),
				List.of(
						tr("Furosémide", "40 mg — 1 cp/jour", "2026-09-01"),
						tr("Bisoprolol", "2.5 mg — 1 cp/jour", "2026-06-15")));

		// P-0002 : Pneumologie, risque moyen
		ajouter(new Patient("P-0002", "Trabelsi", "Karim", 54, "Pneumologie", "BPCO", RiskLevel.MEDIUM),
				List.of(
						cv(88, 92, 37.4, "2026-11-25T10:30:00Z"),
						cv(84, 93, 37.2, "2026-11-25T10:29:00Z")),
				List.of(
						al("A-0010", Severity.WARNING, "DESATURATION", "Saturation en oxygène basse : 92 %", "2026-11-25T10:30:00Z")),
				List.of(
						tr("Salbutamol", "2 bouffées — si gêne", "2026-10-10")));

		// P-0003 : Cardiologie, risque faible
		ajouter(new Patient("P-0003", "Gharbi", "Nesrine", 42, "Cardiologie", "HTA essentielle", RiskLevel.LOW),
				List.of(
						cv(70, 99, 36.8, "2026-11-25T10:30:00Z"),
						cv(68, 99, 36.7, "2026-11-25T10:29:00Z")),
				List.of(),
				List.of(
						tr("Amlodipine", "5 mg — 1 cp/jour", "2026-01-20")));

		// P-0004 : Neurologie, risque moyen
		ajouter(new Patient("P-0004", "Mansour", "Youssef", 71, "Neurologie", "Épilepsie", RiskLevel.MEDIUM),
				List.of(
						cv(95, 97, 37.1, "2026-11-25T10:30:00Z")),
				List.of(
						al("A-0020", Severity.CRITICAL, "CRISE", "Crise convulsive détectée (accélération brutale)", "2026-11-25T09:15:00Z")),
				List.of(
						tr("Lévetiracétam", "500 mg — 2 cp/jour", "2025-11-03")));
	}

	private void ajouter(Patient p, List<ConstanteVitale> cv, List<Alerte> al, List<Traitement> tr) {
		patients.put(p.id(), p);
		constantes.put(p.id(), new ArrayList<>(cv));
		alertes.put(p.id(), new ArrayList<>(al));
		traitements.put(p.id(), new ArrayList<>(tr));
	}

	private static ConstanteVitale cv(int fc, int spo2, double temp, String date) {
		return new ConstanteVitale(fc, spo2, temp, date);
	}

	private static Alerte al(String id, Severity gravite, String type, String message, String date) {
		return new Alerte(id, gravite, type, message, date);
	}

	private static Traitement tr(String medicament, String posologie, String dateDebut) {
		return new Traitement(medicament, posologie, dateDebut);
	}
}
