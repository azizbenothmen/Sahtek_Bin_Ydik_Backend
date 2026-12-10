package com.orchestrator.orchestrator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.UUID;

@Entity
@Table(name = "incidents")
public class incident {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String patientId;

    @Column(nullable = false)
    private String alertType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private incidentStatus status;

    @Column(nullable = false)
    private String dedupKey;

    @Column(nullable = false)
    private Instant detectedAt;

    private Instant lastAlertAt;

    private int alertCount;

    private Instant completedAt;

    private boolean degraded;

    @Enumerated(EnumType.STRING)
    private currentStep step;

    @Column(length = 500)
    private String failureReason;

    protected incident() {
    }

    public incident(String patientId, String alertType, Severity severity, Instant detectedAt) {
        this.id = UUID.randomUUID();
        this.patientId = patientId;
        this.alertType = alertType;
        this.severity = severity;
        this.status = incidentStatus.RECEIVED;
        this.dedupKey = patientId + ":" + alertType;
        this.detectedAt = detectedAt;
        this.lastAlertAt = detectedAt;
        this.alertCount = 1;
        this.step=currentStep.ALERT_RECEIVED;
    }


    public void markInProgress() {
        requireStatus(incidentStatus.RECEIVED);
        this.status = incidentStatus.IN_PROGRESS;
    }

    public void markCompleted(boolean degraded) {
        requireStatus(incidentStatus.IN_PROGRESS);
        this.degraded = degraded;
        this.status = degraded ? incidentStatus.DEGRADED : incidentStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void markFailed(String reason) {
        requireStatus(incidentStatus.IN_PROGRESS);
        this.status = incidentStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = Instant.now();
    }

    public void registerDuplicateAlert(Instant at) {
        this.alertCount++;
        this.lastAlertAt = at;
    }

    public boolean isOpen() {
        return status == incidentStatus.RECEIVED || status == incidentStatus.IN_PROGRESS;
    }

    private void requireStatus(incidentStatus expected) {
        if (this.status != expected) {
            throw new IllegalStateException(
                    "Transition invalide: statut actuel " + status + ", attendu " + expected);
        }
    }


    public UUID getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getAlertType() { return alertType; }
    public Severity getSeverity() { return severity; }
    public incidentStatus getIncidentStatus(){return status; }
    public String getDedupKey() { return dedupKey; }
    public Instant getDetectedAt() { return detectedAt; }
    public Instant getLastAlertAt() { return lastAlertAt; }
    public int getAlertCount() { return alertCount; }
    public Instant getCompletedAt() { return completedAt; }
    public boolean isDegraded() { return degraded; }
    public String getFailureReason() { return failureReason; }
    public currentStep getCurrentStep(){return step;}
}