package com.orchestrator.orchestrator.services;

import org.springframework.web.client.RestTemplate;

import com.orchestrator.orchestrator.model.incident;
import com.orchestrator.orchestrator.model.workflow;
import com.orchestrator.orchestrator.repository.workflowRepository;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Data
public class orchestratorService {
    private final RestTemplate restTemplate;
    private workflowRepository workflowRepository;

    public void startWorkflow(workflow workflow){
        workflow flow=new workflow();
        flow.set
        
    }
}
