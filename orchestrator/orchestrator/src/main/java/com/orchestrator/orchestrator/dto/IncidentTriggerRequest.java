package com.orchestrator.orchestrator.dto;

import com.orchestrator.orchestrator.model.Severity;

public record IncidentTriggerRequest(
        String patientId,
        String alertType,
        Severity severity,
        String message,
        String alertId
) {
}
