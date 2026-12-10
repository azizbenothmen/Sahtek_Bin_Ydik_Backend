package com.soap.soap_patient_record.repository;

import com.soap.soap_patient_record.model.DossierPatient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DossierPatientRepository extends JpaRepository<DossierPatient, String> {
}
