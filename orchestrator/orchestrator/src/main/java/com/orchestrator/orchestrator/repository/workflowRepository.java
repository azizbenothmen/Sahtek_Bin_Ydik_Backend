package com.orchestrator.orchestrator.repository;

import com.orchestrator.orchestrator.model.workflow;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface workflowRepository extends JpaRepository<workflow, String> {

    Optional<workflow> findByIncidentId(String incidentId);

    List<workflow> findAllByOrderByStartedAtDesc();
}
