package com.soap.soap_patient_record.repository;

import com.soap.soap_patient_record.model.EvenementHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface EvenementHistoriqueRepository extends JpaRepository<EvenementHistorique, Long> {

    List<EvenementHistorique> findByIdPatientOrderByDateDesc(String idPatient);

    List<EvenementHistorique> findByIdPatientAndDateBetweenOrderByDateDesc(String idPatient, LocalDate debut, LocalDate fin);
}
