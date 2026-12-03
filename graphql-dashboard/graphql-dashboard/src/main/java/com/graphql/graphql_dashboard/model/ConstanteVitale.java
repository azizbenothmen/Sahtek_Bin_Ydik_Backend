package com.graphql.graphql_dashboard.model;

// Une mesure de constante vitale (le "date" est en ISO 8601)
public record ConstanteVitale(int frequenceCardiaque, int spo2, double temperature, String date) {
}
