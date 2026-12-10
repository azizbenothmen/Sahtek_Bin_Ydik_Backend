package com.soap.soap_patient_record.repository;

import com.soap.soap_patient_record.model.Couverture;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CouvertureRepository extends JpaRepository<Couverture, Long> {

    Optional<Couverture> findByPatientId(String patientId);
}
