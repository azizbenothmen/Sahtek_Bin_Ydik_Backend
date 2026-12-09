package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.PatientDto;
import com.rest.rest_patient_portal.dto.PatientMiseAJourDto;
import com.rest.rest_patient_portal.exception.BadRequestException;
import com.rest.rest_patient_portal.exception.ResourceNotFoundException;
import com.rest.rest_patient_portal.model.Patient;
import com.rest.rest_patient_portal.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public PatientDto consulterProfil(String idPatient) {
        Patient patient = patientRepository.findById(idPatient)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "PATIENT_INTROUVABLE",
                        "Patient introuvable : " + idPatient
                ));
        return toDto(patient);
    }

    @Transactional
    public PatientDto mettreAJourProfil(String idPatient, PatientMiseAJourDto dto) {
        if (dto.telephone() == null && dto.email() == null && dto.adresse() == null) {
            throw new BadRequestException(
                    "REQUETE_INVALIDE",
                    "Au moins un champ (telephone, email ou adresse) doit etre fourni"
            );
        }
        if (dto.email() != null && dto.email().isBlank()) {
            throw new BadRequestException("REQUETE_INVALIDE", "L'email ne peut pas etre vide");
        }
        if (dto.adresse() != null && dto.adresse().isBlank()) {
            throw new BadRequestException("REQUETE_INVALIDE", "L'adresse ne peut pas etre vide");
        }

        Patient patient = patientRepository.findById(idPatient)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "PATIENT_INTROUVABLE",
                        "Patient introuvable : " + idPatient
                ));

        if (dto.telephone() != null) {
            patient.setTelephone(dto.telephone());
        }
        if (dto.email() != null) {
            patient.setEmail(dto.email().trim());
        }
        if (dto.adresse() != null) {
            patient.setAdresse(dto.adresse().trim());
        }

        return toDto(patientRepository.save(patient));
    }

    private PatientDto toDto(Patient p) {
        return new PatientDto(
                p.getIdPatient(),
                p.getNom(),
                p.getPrenom(),
                p.getDateNaissance(),
                p.getTelephone(),
                p.getEmail(),
                p.getAdresse()
        );
    }
}
