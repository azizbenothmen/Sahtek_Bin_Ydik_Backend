package com.orchestrator.orchestrator.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.orchestrator.orchestrator.model.incident;

public interface OrchestratorRepository extends JpaRepository<incident, UUID> {

}
