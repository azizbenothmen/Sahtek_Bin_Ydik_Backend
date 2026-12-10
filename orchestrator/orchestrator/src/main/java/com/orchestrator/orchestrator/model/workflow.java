package com.orchestrator.orchestrator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "workflows")
public class workflow {

    @Id
    private String workflowId;

    @Column(nullable = false)
    private String incidentId;

    private String alertId;
    private String patientId;
    private String alertType;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private workflowStep status;

    private Instant startedAt;
    private Instant updatedAt;
    private Instant completedAt;
    private Boolean assuranceValide;
    private Integer tauxRemboursement;

    @Column(length = 500)
    private String motifRefus;

    private String numeroFeuilleDeSoins;
    private String interventionId;
    private String typeIntervention;
    private String rendezVousUrgence;
    private String patientNomComplet;
    private String serviceHospitalier;
    private String pathologie;
    private String niveauRisque;

    @Column(length = 2000)
    private String consolidatedSummary;

    @Column(length = 1000)
    private String errorMessage;

    private boolean degraded;

    public workflow() {
    }

    public void advanceTo(workflowStep nextStep) {
        this.status = nextStep;
        this.updatedAt = Instant.now();
        if (nextStep == workflowStep.FINISHED) {
            this.completedAt = this.updatedAt;
        }
    }

    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public String getAlertId() { return alertId; }
    public void setAlertId(String alertId) { this.alertId = alertId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public workflowStep getStatus() { return status; }
    public void setStatus(workflowStep status) { this.status = status; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }

    public Boolean getAssuranceValide() { return assuranceValide; }
    public void setAssuranceValide(Boolean assuranceValide) { this.assuranceValide = assuranceValide; }

    public Integer getTauxRemboursement() { return tauxRemboursement; }
    public void setTauxRemboursement(Integer tauxRemboursement) { this.tauxRemboursement = tauxRemboursement; }

    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }

    public String getNumeroFeuilleDeSoins() { return numeroFeuilleDeSoins; }
    public void setNumeroFeuilleDeSoins(String numeroFeuilleDeSoins) { this.numeroFeuilleDeSoins = numeroFeuilleDeSoins; }

    public String getInterventionId() { return interventionId; }
    public void setInterventionId(String interventionId) { this.interventionId = interventionId; }

    public String getTypeIntervention() { return typeIntervention; }
    public void setTypeIntervention(String typeIntervention) { this.typeIntervention = typeIntervention; }

    public String getRendezVousUrgence() { return rendezVousUrgence; }
    public void setRendezVousUrgence(String rendezVousUrgence) { this.rendezVousUrgence = rendezVousUrgence; }

    public String getPatientNomComplet() { return patientNomComplet; }
    public void setPatientNomComplet(String patientNomComplet) { this.patientNomComplet = patientNomComplet; }

    public String getServiceHospitalier() { return serviceHospitalier; }
    public void setServiceHospitalier(String serviceHospitalier) { this.serviceHospitalier = serviceHospitalier; }

    public String getPathologie() { return pathologie; }
    public void setPathologie(String pathologie) { this.pathologie = pathologie; }

    public String getNiveauRisque() { return niveauRisque; }
    public void setNiveauRisque(String niveauRisque) { this.niveauRisque = niveauRisque; }

    public String getConsolidatedSummary() { return consolidatedSummary; }
    public void setConsolidatedSummary(String consolidatedSummary) { this.consolidatedSummary = consolidatedSummary; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public boolean isDegraded() { return degraded; }
    public void setDegraded(boolean degraded) { this.degraded = degraded; }
}
