package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.PraticienDto;
import com.rest.rest_patient_portal.model.Praticien;
import com.rest.rest_patient_portal.repository.PraticienRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PraticienService {

    private final PraticienRepository praticienRepository;

    public PraticienService(PraticienRepository praticienRepository) {
        this.praticienRepository = praticienRepository;
    }

    public List<PraticienDto> lister(String specialite) {
        List<Praticien> praticiens = (specialite != null && !specialite.isBlank())
                ? praticienRepository.findBySpecialiteIgnoreCase(specialite.trim())
                : praticienRepository.findAll();
        return praticiens.stream().map(this::toDto).toList();
    }

    private PraticienDto toDto(Praticien p) {
        return new PraticienDto(
                p.getId(),
                p.getNom(),
                p.getPrenom(),
                p.getSpecialite(),
                p.getServiceHospitalier()
        );
    }
}
