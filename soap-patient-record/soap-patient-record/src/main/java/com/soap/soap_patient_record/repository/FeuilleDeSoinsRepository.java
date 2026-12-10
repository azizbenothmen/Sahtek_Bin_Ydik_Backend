package com.soap.soap_patient_record.repository;

import com.soap.soap_patient_record.model.FeuilleDeSoins;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeuilleDeSoinsRepository extends JpaRepository<FeuilleDeSoins, String> {

    List<FeuilleDeSoins> findByIdPatientOrderByDateEmissionDesc(String idPatient);
}
