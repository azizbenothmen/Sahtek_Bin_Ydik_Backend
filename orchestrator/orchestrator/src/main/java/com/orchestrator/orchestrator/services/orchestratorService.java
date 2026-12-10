package com.orchestrator.orchestrator.services;

import com.orchestrator.orchestrator.client.GatewayNotificationClient;
import com.orchestrator.orchestrator.client.GraphqlDashboardClient;
import com.orchestrator.orchestrator.client.GraphqlDashboardClient.PatientClinicalData;
import com.orchestrator.orchestrator.client.RestPortalClient;
import com.orchestrator.orchestrator.client.RestPortalClient.InterventionResponse;
import com.orchestrator.orchestrator.client.SoapPatientClient;
import com.orchestrator.orchestrator.client.SoapPatientClient.SoapVerificationResult;
import com.orchestrator.orchestrator.config.OrchestratorProperties;
import com.orchestrator.orchestrator.dto.IncidentTriggerRequest;
import com.orchestrator.orchestrator.dto.IncidentWorkflowResponse;
import com.orchestrator.orchestrator.model.Severity;
import com.orchestrator.orchestrator.model.incident;
import com.orchestrator.orchestrator.model.incidentStatus;
import com.orchestrator.orchestrator.model.workflow;
import com.orchestrator.orchestrator.model.workflowStep;
import com.orchestrator.orchestrator.repository.OrchestratorRepository;
import com.orchestrator.orchestrator.repository.workflowRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.smarthealth.gateway.grpc.BroadcastAck;
import tn.smarthealth.gateway.grpc.IncidentReportNotification;
import tn.smarthealth.gateway.grpc.IncidentSeverity;
import tn.smarthealth.telemetry.Alert;

@Service
public class orchestratorService {

    private static final Logger log = LoggerFactory.getLogger(orchestratorService.class);

    private final OrchestratorRepository incidentRepository;
    private final workflowRepository workflowRepository;
    private final OrchestratorProperties properties;
    private final SoapPatientClient soapClient;
    private final RestPortalClient restClient;
    private final GraphqlDashboardClient graphqlClient;
    private final GatewayNotificationClient gatewayClient;

    public orchestratorService(
            OrchestratorRepository incidentRepository,
            workflowRepository workflowRepository,
            OrchestratorProperties properties,
            SoapPatientClient soapClient,
            RestPortalClient restClient,
            GraphqlDashboardClient graphqlClient,
            GatewayNotificationClient gatewayClient
    ) {
        this.incidentRepository = incidentRepository;
        this.workflowRepository = workflowRepository;
        this.properties = properties;
        this.soapClient = soapClient;
        this.restClient = restClient;
        this.graphqlClient = graphqlClient;
        this.gatewayClient = gatewayClient;
    }

    private record AcquisitionResult(incident incidentEntity, workflow workflowEntity, boolean deduplicated) {
    }

    public IncidentWorkflowResponse handleTelemetryAlert(Alert alert) {
        Severity severity = alert.getSeverity() == tn.smarthealth.telemetry.Severity.CRITICAL
                ? Severity.CRITICAL
                : Severity.WARNING;
        return processAlert(
                alert.getPatientId(),
                alert.getType(),
                severity,
                alert.getMessage(),
                alert.getAlertId()
        );
    }

    public IncidentWorkflowResponse handleManualTrigger(IncidentTriggerRequest request) {
        String alertId = (request.alertId() != null && !request.alertId().isBlank())
                ? request.alertId()
                : "MAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Severity severity = request.severity() != null ? request.severity() : Severity.CRITICAL;
        return processAlert(
                request.patientId(),
                request.alertType(),
                severity,
                request.message(),
                alertId
        );
    }

    public IncidentWorkflowResponse processAlert(
            String patientId,
            String alertType,
            Severity severity,
            String message,
            String alertId
    ) {
        AcquisitionResult acquired = acquireOrCreateIncident(patientId, alertType, severity, alertId);
        if (acquired.deduplicated()) {
            log.info("Alerte dedupliquee pour {} ({}) -> incident {}",
                    patientId, alertType, acquired.incidentEntity().getId());
            return IncidentWorkflowResponse.from(acquired.incidentEntity(), acquired.workflowEntity(), true);
        }

        incident inc = acquired.incidentEntity();
        workflow wf = acquired.workflowEntity();
        executeWorkflow(inc, wf, message);
        return IncidentWorkflowResponse.from(inc, wf, false);
    }

    private synchronized AcquisitionResult acquireOrCreateIncident(
            String patientId,
            String alertType,
            Severity severity,
            String alertId
    ) {
        Instant now = Instant.now();
        String dedupKey = patientId + ":" + alertType;
        Optional<incident> latestOpt = incidentRepository.findTopByDedupKeyOrderByDetectedAtDesc(dedupKey);

        if (latestOpt.isPresent()) {
            incident latest = latestOpt.get();
            long elapsedSeconds = Duration.between(latest.getLastAlertAt(), now).getSeconds();
            boolean withinWindow = latest.isOpen() || elapsedSeconds < properties.getDedupWindowSeconds();
            boolean notEscalated = severity.ordinal() <= latest.getSeverity().ordinal();

            if (withinWindow && notEscalated) {
                latest.registerDuplicateAlert(now);
                incidentRepository.save(latest);
                workflow existingWf = workflowRepository.findByIncidentId(latest.getId().toString()).orElse(null);
                return new AcquisitionResult(latest, existingWf, true);
            }
        }

        incident inc = new incident(patientId, alertType, severity, now);
        inc.markInProgress();
        incidentRepository.save(inc);

        workflow wf = new workflow();
        wf.setWorkflowId(UUID.randomUUID().toString());
        wf.setIncidentId(inc.getId().toString());
        wf.setAlertId(alertId);
        wf.setPatientId(patientId);
        wf.setAlertType(alertType);
        wf.setSeverity(severity);
        wf.setStatus(workflowStep.ALERT_RECEIVED);
        wf.setStartedAt(now);
        wf.setUpdatedAt(now);
        workflowRepository.save(wf);

        return new AcquisitionResult(inc, wf, false);
    }

    private void executeWorkflow(incident inc, workflow wf, String alertMessage) {
        List<String> errors = new ArrayList<>();
        int clinicalFailures = 0;

        // Etape 2 : Verification dossier patient & droits CNAM (SOAP)
        wf.advanceTo(workflowStep.PATIENT_VERIFICATION);
        workflowRepository.save(wf);

        String codeActe = inc.getSeverity() == Severity.CRITICAL ? "AMB1" : "CS1";
        try {
            SoapVerificationResult soapResult = soapClient.verifyRightsAndEmitCareSheet(
                    inc.getPatientId(), codeActe, "DR-URGENCE");
            wf.setAssuranceValide(soapResult.droitsValides());
            wf.setTauxRemboursement(soapResult.tauxRemboursement() != null ? soapResult.tauxRemboursement() : 0);
            wf.setMotifRefus(soapResult.motifRefus());
            wf.setNumeroFeuilleDeSoins(soapResult.numeroFeuilleDeSoins());
            if (soapResult.patientNomComplet() != null && !soapResult.patientNomComplet().isBlank()) {
                wf.setPatientNomComplet(soapResult.patientNomComplet());
            }
            log.info("[{}] SOAP CNAM: droitsValides={}, taux={}%, feuille={}",
                    inc.getId(), wf.getAssuranceValide(), wf.getTauxRemboursement(), wf.getNumeroFeuilleDeSoins());
        } catch (Exception ex) {
            clinicalFailures++;
            wf.setAssuranceValide(false);
            wf.setTauxRemboursement(0);
            errors.add("SOAP: " + ex.getMessage());
            log.warn("[{}] Echec etape SOAP: {}", inc.getId(), ex.getMessage());
        }
        workflowRepository.save(wf);

        // Etape 3 : Declenchement intervention urgence / RDV (REST)
        wf.advanceTo(workflowStep.EMERGENCY_DISPATCH);
        workflowRepository.save(wf);

        try {
            InterventionResponse intervention = restClient.dispatchEmergency(
                    inc.getPatientId(), inc.getSeverity(), inc.getAlertType(), alertMessage);
            wf.setInterventionId(String.valueOf(intervention.id()));
            wf.setTypeIntervention(intervention.typeIntervention());
            String rdvLabel = intervention.idRendezVous() != null
                    ? "RDV-" + intervention.idRendezVous()
                    : "AMBULANCE-" + intervention.id();
            wf.setRendezVousUrgence(rdvLabel);
            log.info("[{}] REST Intervention: id={}, type={}, rdv={}",
                    inc.getId(), wf.getInterventionId(), wf.getTypeIntervention(), rdvLabel);
        } catch (Exception ex) {
            clinicalFailures++;
            errors.add("REST: " + ex.getMessage());
            log.warn("[{}] Echec etape REST: {}", inc.getId(), ex.getMessage());
        }
        workflowRepository.save(wf);

        // Etape 4 : Consolidation fiche clinique (GraphQL)
        wf.advanceTo(workflowStep.REPORT_CONSOLIDATION);
        workflowRepository.save(wf);

        PatientClinicalData clinical = null;
        try {
            clinical = graphqlClient.fetchPatientClinicalContext(inc.getPatientId());
            if (clinical != null) {
                if (wf.getPatientNomComplet() == null || wf.getPatientNomComplet().isBlank()) {
                    wf.setPatientNomComplet((clinical.prenom() + " " + clinical.nom()).trim());
                }
                wf.setServiceHospitalier(clinical.service());
                wf.setPathologie(clinical.pathologie());
                wf.setNiveauRisque(clinical.niveauRisque());
            }
            log.info("[{}] GraphQL Consolidation: service={}, pathologie={}",
                    inc.getId(), wf.getServiceHospitalier(), wf.getPathologie());
        } catch (Exception ex) {
            clinicalFailures++;
            errors.add("GraphQL: " + ex.getMessage());
            log.warn("[{}] Echec etape GraphQL: {}", inc.getId(), ex.getMessage());
        }

        String summary = buildConsolidatedSummary(inc, wf, clinical, alertMessage);
        wf.setConsolidatedSummary(summary);
        workflowRepository.save(wf);

        // Etape 5 : Diffusion temps reel vers API Gateway (gRPC -> SSE)
        wf.advanceTo(workflowStep.REPORT_BROADCAST);
        workflowRepository.save(wf);

        try {
            IncidentReportNotification notification = IncidentReportNotification.newBuilder()
                    .setIncidentId(inc.getId().toString())
                    .setPatientId(inc.getPatientId())
                    .setAlertId(wf.getAlertId() != null ? wf.getAlertId() : "")
                    .setAlertType(inc.getAlertType())
                    .setSeverity(inc.getSeverity() == Severity.CRITICAL
                            ? IncidentSeverity.CRITICAL
                            : IncidentSeverity.WARNING)
                    .setStatus(errors.isEmpty() ? incidentStatus.COMPLETED.name() : incidentStatus.DEGRADED.name())
                    .setStep(workflowStep.REPORT_BROADCAST.name())
                    .setAssuranceValide(Boolean.TRUE.equals(wf.getAssuranceValide()))
                    .setTauxRemboursement(wf.getTauxRemboursement() != null ? wf.getTauxRemboursement() : 0)
                    .setInterventionId(wf.getInterventionId() != null ? wf.getInterventionId() : "")
                    .setRendezVousUrgence(wf.getRendezVousUrgence() != null ? wf.getRendezVousUrgence() : "")
                    .setMessage(summary)
                    .setTimestamp(Instant.now().toString())
                    .build();
            BroadcastAck ack = gatewayClient.publishReport(notification);
            log.info("[{}] gRPC Gateway broadcast: delivered={}, activeClients={}",
                    inc.getId(), ack.getDelivered(), ack.getActiveClients());
        } catch (Exception ex) {
            errors.add("Gateway: " + ex.getMessage());
            log.warn("[{}] Echec diffusion gRPC Gateway: {}", inc.getId(), ex.getMessage());
        }

        // Cloture
        boolean degraded = !errors.isEmpty();
        wf.setDegraded(degraded);
        if (!errors.isEmpty()) {
            wf.setErrorMessage(String.join(" | ", errors));
        }

        if (clinicalFailures == 3) {
            inc.markFailed(wf.getErrorMessage());
        } else {
            inc.markCompleted(degraded);
        }
        wf.advanceTo(workflowStep.FINISHED);

        incidentRepository.save(inc);
        workflowRepository.save(wf);
    }

    private String buildConsolidatedSummary(
            incident inc,
            workflow wf,
            PatientClinicalData clinical,
            String alertMessage
    ) {
        String patientLabel = wf.getPatientNomComplet() != null && !wf.getPatientNomComplet().isBlank()
                ? wf.getPatientNomComplet() + " (" + inc.getPatientId() + ")"
                : inc.getPatientId();
        String serviceInfo = clinical != null && clinical.service() != null
                ? " | Service: " + clinical.service()
                        + (clinical.pathologie() != null ? " (" + clinical.pathologie() + ")" : "")
                : "";
        String cnamInfo = Boolean.TRUE.equals(wf.getAssuranceValide())
                ? " | CNAM: Valide (" + wf.getTauxRemboursement() + "%"
                        + (wf.getNumeroFeuilleDeSoins() != null ? ", Feuille " + wf.getNumeroFeuilleDeSoins() : "")
                        + ")"
                : " | CNAM: Non valide" + (wf.getMotifRefus() != null ? " (" + wf.getMotifRefus() + ")" : "");
        String interventionInfo = wf.getTypeIntervention() != null
                ? " | Intervention: " + wf.getTypeIntervention() + " [" + wf.getRendezVousUrgence() + "]"
                : " | Intervention: Non declenchee";
        String detail = (alertMessage != null && !alertMessage.isBlank()) ? alertMessage : inc.getAlertType();

        return "[" + inc.getSeverity() + "] " + patientLabel + " - " + detail
                + serviceInfo + cnamInfo + interventionInfo;
    }

    public List<IncidentWorkflowResponse> listIncidents(String patientId, incidentStatus status) {
        List<incident> incidents;
        if (patientId != null && !patientId.isBlank()) {
            incidents = incidentRepository.findByPatientIdOrderByDetectedAtDesc(patientId);
        } else if (status != null) {
            incidents = incidentRepository.findByStatusOrderByDetectedAtDesc(status);
        } else {
            incidents = incidentRepository.findAllByOrderByDetectedAtDesc();
        }
        return incidents.stream()
                .map(inc -> IncidentWorkflowResponse.from(
                        inc,
                        workflowRepository.findByIncidentId(inc.getId().toString()).orElse(null),
                        false))
                .toList();
    }

    public Optional<IncidentWorkflowResponse> getIncident(UUID id) {
        return incidentRepository.findById(id)
                .map(inc -> IncidentWorkflowResponse.from(
                        inc,
                        workflowRepository.findByIncidentId(inc.getId().toString()).orElse(null),
                        false));
    }

    public List<workflow> listWorkflows() {
        return workflowRepository.findAllByOrderByStartedAtDesc();
    }

    public Optional<workflow> getWorkflow(String workflowId) {
        return workflowRepository.findById(workflowId);
    }

    public Optional<workflow> getWorkflowByIncidentId(String incidentId) {
        return workflowRepository.findByIncidentId(incidentId);
    }
}
