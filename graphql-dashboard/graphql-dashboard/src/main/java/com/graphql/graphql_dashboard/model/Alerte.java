package com.graphql.graphql_dashboard.model;

// Une alerte emise par la telemétrie (gravite = Severity du schema)
public record Alerte(String id, Severity gravite, String type, String message, String date) {
}
