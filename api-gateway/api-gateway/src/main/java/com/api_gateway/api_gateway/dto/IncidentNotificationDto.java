package com.api_gateway.api_gateway.dto;

import java.time.Instant;

public record IncidentNotificationDto(
        String incidentId,
        String patientId,
        String alertId,
        String alertType,
        String severity,
        String status,
        String step,
        boolean assuranceValide,
        Integer tauxRemboursement,
        String interventionId,
        String rendezVousUrgence,
        String message,
        String timestamp
) {
    public IncidentNotificationDto withDefaultTimestamp() {
        if (timestamp != null && !timestamp.isBlank()) {
            return this;
        }
        return new IncidentNotificationDto(
                incidentId,
                patientId,
                alertId,
                alertType,
                severity,
                status,
                step,
                assuranceValide,
                tauxRemboursement,
                interventionId,
                rendezVousUrgence,
                message,
                Instant.now().toString()
        );
    }
}
