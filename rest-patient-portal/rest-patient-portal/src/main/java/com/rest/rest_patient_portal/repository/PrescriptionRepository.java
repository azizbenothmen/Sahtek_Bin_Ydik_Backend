package com.rest.rest_patient_portal.repository;

import com.rest.rest_patient_portal.model.Prescription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByIdPatientOrderByDatePrescriptionDescIdDesc(String idPatient);
}
