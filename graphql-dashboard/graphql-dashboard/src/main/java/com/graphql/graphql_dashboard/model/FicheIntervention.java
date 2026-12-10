package com.graphql.graphql_dashboard.model;


public record FicheIntervention(
		String id,
		Patient patient,
		Alerte alerte,
		boolean couvertureAssurance,
		Integer tauxRemboursement,
		String rendezVousUrgence,
		String creeLe) {
}
