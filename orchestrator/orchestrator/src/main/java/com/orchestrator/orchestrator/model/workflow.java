package com.orchestrator.orchestrator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import lombok.*;

@Data
@Setter
public class workflow {
    @Id
    private String workflowId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private workflowStep status;
    private String incidentId;

}
