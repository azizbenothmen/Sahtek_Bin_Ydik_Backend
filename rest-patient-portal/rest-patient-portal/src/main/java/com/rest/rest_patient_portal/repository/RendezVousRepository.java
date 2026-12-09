package com.rest.rest_patient_portal.repository;

import com.rest.rest_patient_portal.model.RendezVous;
import com.rest.rest_patient_portal.model.StatutRendezVous;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    List<RendezVous> findByIdPatientOrderByDebutDesc(String idPatient);

    List<RendezVous> findByIdPatientAndStatutOrderByDebutDesc(String idPatient, StatutRendezVous statut);
}
