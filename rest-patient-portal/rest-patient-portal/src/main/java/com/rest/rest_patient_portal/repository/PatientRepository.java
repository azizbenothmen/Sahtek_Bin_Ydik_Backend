package com.rest.rest_patient_portal.repository;

import com.rest.rest_patient_portal.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, String> {
}
