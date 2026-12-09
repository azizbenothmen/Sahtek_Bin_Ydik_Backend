package com.rest.rest_patient_portal.repository;

import com.rest.rest_patient_portal.model.Praticien;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PraticienRepository extends JpaRepository<Praticien, String> {

    List<Praticien> findBySpecialiteIgnoreCase(String specialite);
}
