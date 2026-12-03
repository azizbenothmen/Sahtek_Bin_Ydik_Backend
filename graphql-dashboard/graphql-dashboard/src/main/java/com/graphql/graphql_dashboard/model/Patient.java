package com.graphql.graphql_dashboard.model;


public record Patient(
		String id,
		String nom,
		String prenom,
		int age,
		String service,
		String pathologie,
		RiskLevel niveauRisque) {
}
