package com.orchestrator.orchestrator.repository;

import com.orchestrator.orchestrator.model.incident;
import com.orchestrator.orchestrator.model.incidentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrchestratorRepository extends JpaRepository<incident, UUID> {

    Optional<incident> findTopByDedupKeyOrderByDetectedAtDesc(String dedupKey);

    List<incident> findByPatientIdOrderByDetectedAtDesc(String patientId);

    List<incident> findByStatusOrderByDetectedAtDesc(incidentStatus status);

    List<incident> findAllByOrderByDetectedAtDesc();
}
