package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.MedicamentDto;
import com.rest.rest_patient_portal.dto.PrescriptionDto;
import com.rest.rest_patient_portal.exception.ResourceNotFoundException;
import com.rest.rest_patient_portal.model.Prescription;
import com.rest.rest_patient_portal.repository.PatientRepository;
import com.rest.rest_patient_portal.repository.PrescriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
    }

    public List<PrescriptionDto> listerParPatient(String idPatient) {
        if (!patientRepository.existsById(idPatient)) {
            throw new ResourceNotFoundException("PATIENT_INTROUVABLE", "Patient introuvable : " + idPatient);
        }
        return prescriptionRepository.findByIdPatientOrderByDatePrescriptionDescIdDesc(idPatient)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private PrescriptionDto toDto(Prescription p) {
        List<MedicamentDto> medicaments = p.getMedicaments().stream()
                .map(m -> new MedicamentDto(m.getNom(), m.getPosologie(), m.getDureeJours()))
                .toList();
        return new PrescriptionDto(
                p.getId(),
                p.getIdPatient(),
                p.getIdPraticien(),
                p.getDatePrescription(),
                medicaments,
                List.copyOf(p.getExamens())
        );
    }
}
