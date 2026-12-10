package com.rest.rest_patient_portal.repository;

import com.rest.rest_patient_portal.model.Creneau;
import com.rest.rest_patient_portal.model.StatutCreneau;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CreneauRepository extends JpaRepository<Creneau, Long>, JpaSpecificationExecutor<Creneau> {

    Optional<Creneau> findFirstByStatutAndDebutAfterOrderByDebutAsc(StatutCreneau statut, OffsetDateTime debut);
}
