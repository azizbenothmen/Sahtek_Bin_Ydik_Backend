package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.RendezVousCreationDto;
import com.rest.rest_patient_portal.dto.RendezVousDto;
import com.rest.rest_patient_portal.dto.RendezVousModificationDto;
import com.rest.rest_patient_portal.exception.BusinessConflictException;
import com.rest.rest_patient_portal.exception.ResourceNotFoundException;
import com.rest.rest_patient_portal.model.Creneau;
import com.rest.rest_patient_portal.model.RendezVous;
import com.rest.rest_patient_portal.model.StatutCreneau;
import com.rest.rest_patient_portal.model.StatutRendezVous;
import com.rest.rest_patient_portal.repository.CreneauRepository;
import com.rest.rest_patient_portal.repository.PatientRepository;
import com.rest.rest_patient_portal.repository.RendezVousRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RendezVousService {

    private final RendezVousRepository rendezVousRepository;
    private final CreneauRepository creneauRepository;
    private final PatientRepository patientRepository;

    public RendezVousService(
            RendezVousRepository rendezVousRepository,
            CreneauRepository creneauRepository,
            PatientRepository patientRepository
    ) {
        this.rendezVousRepository = rendezVousRepository;
        this.creneauRepository = creneauRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public List<RendezVousDto> listerParPatient(String idPatient, StatutRendezVous statut) {
        if (!patientRepository.existsById(idPatient)) {
            throw new ResourceNotFoundException("PATIENT_INTROUVABLE", "Patient introuvable : " + idPatient);
        }
        List<RendezVous> liste = (statut != null)
                ? rendezVousRepository.findByIdPatientAndStatutOrderByDebutDesc(idPatient, statut)
                : rendezVousRepository.findByIdPatientOrderByDebutDesc(idPatient);
        return liste.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public RendezVousDto consulter(Long idRendezVous) {
        RendezVous rdv = rendezVousRepository.findById(idRendezVous)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RENDEZ_VOUS_INTROUVABLE",
                        "Rendez-vous introuvable : " + idRendezVous
                ));
        return toDto(rdv);
    }

    @Transactional
    public RendezVousDto creer(RendezVousCreationDto dto) {
        if (!patientRepository.existsById(dto.idPatient())) {
            throw new ResourceNotFoundException("PATIENT_INTROUVABLE", "Patient introuvable : " + dto.idPatient());
        }

        Creneau creneau = creneauRepository.findById(dto.idCreneau())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CRENEAU_INTROUVABLE",
                        "Creneau introuvable : " + dto.idCreneau()
                ));

        verifierCreneauDisponible(creneau);

        creneau.setStatut(StatutCreneau.OCCUPE);
        creneauRepository.save(creneau);

        RendezVous rdv = new RendezVous(
                dto.idPatient(),
                creneau.getId(),
                creneau.getIdPraticien(),
                creneau.getDebut(),
                creneau.getFin(),
                dto.motif(),
                StatutRendezVous.CONFIRME,
                false
        );

        return toDto(rendezVousRepository.save(rdv));
    }

    @Transactional
    public RendezVousDto modifier(Long idRendezVous, RendezVousModificationDto dto) {
        RendezVous rdv = rendezVousRepository.findById(idRendezVous)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RENDEZ_VOUS_INTROUVABLE",
                        "Rendez-vous introuvable : " + idRendezVous
                ));

        OffsetDateTime maintenant = OffsetDateTime.now(ZoneOffset.UTC);
        if (rdv.getStatut() != StatutRendezVous.CONFIRME || !rdv.getDebut().isAfter(maintenant)) {
            throw new BusinessConflictException(
                    "RENDEZ_VOUS_NON_MODIFIABLE",
                    "Impossible de modifier un rendez-vous annule, termine ou passe"
            );
        }

        Creneau nouveauCreneau = creneauRepository.findById(dto.idCreneau())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CRENEAU_INTROUVABLE",
                        "Creneau introuvable : " + dto.idCreneau()
                ));

        if (!nouveauCreneau.getId().equals(rdv.getIdCreneau())) {
            verifierCreneauDisponible(nouveauCreneau);

            creneauRepository.findById(rdv.getIdCreneau()).ifPresent(ancienCreneau -> {
                ancienCreneau.setStatut(StatutCreneau.LIBRE);
                creneauRepository.save(ancienCreneau);
            });

            nouveauCreneau.setStatut(StatutCreneau.OCCUPE);
            creneauRepository.save(nouveauCreneau);

            rdv.setIdCreneau(nouveauCreneau.getId());
            rdv.setIdPraticien(nouveauCreneau.getIdPraticien());
            rdv.setDebut(nouveauCreneau.getDebut());
            rdv.setFin(nouveauCreneau.getFin());
        }

        if (dto.motif() != null) {
            rdv.setMotif(dto.motif());
        }

        return toDto(rendezVousRepository.save(rdv));
    }

    @Transactional
    public RendezVousDto annuler(Long idRendezVous) {
        RendezVous rdv = rendezVousRepository.findById(idRendezVous)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RENDEZ_VOUS_INTROUVABLE",
                        "Rendez-vous introuvable : " + idRendezVous
                ));

        if (rdv.getStatut() == StatutRendezVous.ANNULE) {
            throw new BusinessConflictException(
                    "RENDEZ_VOUS_DEJA_ANNULE",
                    "Ce rendez-vous est deja annule"
            );
        }
        if (rdv.getStatut() == StatutRendezVous.TERMINE) {
            throw new BusinessConflictException(
                    "RENDEZ_VOUS_TERMINE",
                    "Impossible d'annuler un rendez-vous deja termine"
            );
        }

        rdv.setStatut(StatutRendezVous.ANNULE);
        creneauRepository.findById(rdv.getIdCreneau()).ifPresent(creneau -> {
            creneau.setStatut(StatutCreneau.LIBRE);
            creneauRepository.save(creneau);
        });

        return toDto(rendezVousRepository.save(rdv));
    }

    private void verifierCreneauDisponible(Creneau creneau) {
        if (creneau.getStatut() != StatutCreneau.LIBRE) {
            throw new BusinessConflictException(
                    "CRENEAU_DEJA_PRIS",
                    "Le creneau selectionne est deja occupe : " + creneau.getId()
            );
        }
        if (!creneau.getDebut().isAfter(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new BusinessConflictException(
                    "CRENEAU_PASSE",
                    "Impossible de reserver un creneau passe : " + creneau.getId()
            );
        }
    }

    public RendezVousDto toDto(RendezVous rdv) {
        return new RendezVousDto(
                rdv.getId(),
                rdv.getIdPatient(),
                rdv.getIdCreneau(),
                rdv.getIdPraticien(),
                rdv.getDebut(),
                rdv.getFin(),
                rdv.getMotif(),
                rdv.getStatut(),
                rdv.isUrgent()
        );
    }
}
