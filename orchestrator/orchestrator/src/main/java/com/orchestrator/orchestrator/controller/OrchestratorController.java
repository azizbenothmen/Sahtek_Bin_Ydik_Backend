package com.orchestrator.orchestrator.controller;

import com.orchestrator.orchestrator.dto.IncidentTriggerRequest;
import com.orchestrator.orchestrator.dto.IncidentWorkflowResponse;
import com.orchestrator.orchestrator.model.incidentStatus;
import com.orchestrator.orchestrator.model.workflow;
import com.orchestrator.orchestrator.services.orchestratorService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
public class OrchestratorController {

    private final orchestratorService orchestratorService;

    public OrchestratorController(orchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping("/incidents")
    public ResponseEntity<IncidentWorkflowResponse> triggerIncident(@RequestBody IncidentTriggerRequest request) {
        if (request == null || request.patientId() == null || request.patientId().isBlank()
                || request.alertType() == null || request.alertType().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId et alertType sont obligatoires");
        }
        IncidentWorkflowResponse response = orchestratorService.handleManualTrigger(request);
        HttpStatus status = response.deduplicated() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/incidents")
    public List<IncidentWorkflowResponse> listIncidents(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) incidentStatus status
    ) {
        return orchestratorService.listIncidents(patientId, status);
    }

    @GetMapping("/incidents/{id}")
    public IncidentWorkflowResponse getIncident(@PathVariable UUID id) {
        return orchestratorService.getIncident(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident introuvable: " + id));
    }

    @GetMapping("/workflows")
    public List<workflow> listWorkflows() {
        return orchestratorService.listWorkflows();
    }

    @GetMapping("/workflows/{workflowId}")
    public workflow getWorkflow(@PathVariable String workflowId) {
        return orchestratorService.getWorkflow(workflowId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workflow introuvable: " + workflowId));
    }

    @GetMapping("/workflows/incident/{incidentId}")
    public workflow getWorkflowByIncident(@PathVariable String incidentId) {
        return orchestratorService.getWorkflowByIncidentId(incidentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workflow introuvable pour incident: " + incidentId));
    }
}
