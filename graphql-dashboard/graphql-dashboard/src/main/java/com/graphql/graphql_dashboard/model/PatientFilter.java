package com.graphql.graphql_dashboard.model;

// Filtre optionnel de la requete patients(filter: ...) — champ absent = pas de filtre
public record PatientFilter(String service, String pathologie, RiskLevel niveauRisque) {
}
