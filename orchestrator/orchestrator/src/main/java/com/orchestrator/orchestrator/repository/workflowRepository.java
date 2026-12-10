package com.orchestrator.orchestrator.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.orchestrator.orchestrator.model.workflow;


public interface workflowRepository extends JpaRepository<workflow, String> {

}
