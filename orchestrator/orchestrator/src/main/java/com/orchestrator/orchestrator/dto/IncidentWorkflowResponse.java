package com.orchestrator.orchestrator.dto;

import com.orchestrator.orchestrator.model.Severity;
import com.orchestrator.orchestrator.model.incident;
import com.orchestrator.orchestrator.model.incidentStatus;
import com.orchestrator.orchestrator.model.workflow;
import com.orchestrator.orchestrator.model.workflowStep;
import java.time.Instant;
import java.util.UUID;

public record IncidentWorkflowResponse(
        UUID incidentId,
        String patientId,
        String alertType,
        Severity severity,
        incidentStatus status,
        int alertCount,
        boolean degraded,
        boolean deduplicated,
        String failureReason,
        Instant detectedAt,
        Instant completedAt,
        String workflowId,
        workflowStep currentStep,
        String alertId,
        Boolean assuranceValide,
        Integer tauxRemboursement,
        String motifRefus,
        String numeroFeuilleDeSoins,
        String interventionId,
        String typeIntervention,
        String rendezVousUrgence,
        String patientNomComplet,
        String serviceHospitalier,
        String pathologie,
        String niveauRisque,
        String consolidatedSummary
) {
    public static IncidentWorkflowResponse from(incident inc, workflow wf, boolean deduplicated) {
        return new IncidentWorkflowResponse(
                inc.getId(),
                inc.getPatientId(),
                inc.getAlertType(),
                inc.getSeverity(),
                inc.getIncidentStatus(),
                inc.getAlertCount(),
                inc.isDegraded(),
                deduplicated,
                inc.getFailureReason(),
                inc.getDetectedAt(),
                inc.getCompletedAt(),
                wf != null ? wf.getWorkflowId() : null,
                wf != null ? wf.getStatus() : null,
                wf != null ? wf.getAlertId() : null,
                wf != null ? wf.getAssuranceValide() : null,
                wf != null ? wf.getTauxRemboursement() : null,
                wf != null ? wf.getMotifRefus() : null,
                wf != null ? wf.getNumeroFeuilleDeSoins() : null,
                wf != null ? wf.getInterventionId() : null,
                wf != null ? wf.getTypeIntervention() : null,
                wf != null ? wf.getRendezVousUrgence() : null,
                wf != null ? wf.getPatientNomComplet() : null,
                wf != null ? wf.getServiceHospitalier() : null,
                wf != null ? wf.getPathologie() : null,
                wf != null ? wf.getNiveauRisque() : null,
                wf != null ? wf.getConsolidatedSummary() : null
        );
    }
}
