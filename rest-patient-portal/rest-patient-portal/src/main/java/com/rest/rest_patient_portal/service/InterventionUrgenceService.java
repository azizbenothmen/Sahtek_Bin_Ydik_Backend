package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.InterventionUrgenceCreationDto;
import com.rest.rest_patient_portal.dto.InterventionUrgenceDto;
import com.rest.rest_patient_portal.exception.BadRequestException;
import com.rest.rest_patient_portal.exception.BusinessConflictException;
import com.rest.rest_patient_portal.exception.ResourceNotFoundException;
import com.rest.rest_patient_portal.model.Creneau;
import com.rest.rest_patient_portal.model.InterventionUrgence;
import com.rest.rest_patient_portal.model.NiveauGravite;
import com.rest.rest_patient_portal.model.NiveauGraviteRequete;
import com.rest.rest_patient_portal.model.RendezVous;
import com.rest.rest_patient_portal.model.StatutCreneau;
import com.rest.rest_patient_portal.model.StatutIntervention;
import com.rest.rest_patient_portal.model.StatutRendezVous;
import com.rest.rest_patient_portal.model.TypeIntervention;
import com.rest.rest_patient_portal.repository.CreneauRepository;
import com.rest.rest_patient_portal.repository.InterventionUrgenceRepository;
import com.rest.rest_patient_portal.repository.PatientRepository;
import com.rest.rest_patient_portal.repository.RendezVousRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InterventionUrgenceService {

    private final InterventionUrgenceRepository interventionUrgenceRepository;
    private final PatientRepository patientRepository;
    private final CreneauRepository creneauRepository;
    private final RendezVousRepository rendezVousRepository;

    public InterventionUrgenceService(
            InterventionUrgenceRepository interventionUrgenceRepository,
            PatientRepository patientRepository,
            CreneauRepository creneauRepository,
            RendezVousRepository rendezVousRepository
    ) {
        this.interventionUrgenceRepository = interventionUrgenceRepository;
        this.patientRepository = patientRepository;
        this.creneauRepository = creneauRepository;
        this.rendezVousRepository = rendezVousRepository;
    }

    @Transactional
    public InterventionUrgenceDto declencher(InterventionUrgenceCreationDto dto) {
        if (!patientRepository.existsById(dto.idPatient())) {
            throw new ResourceNotFoundException("PATIENT_INTROUVABLE", "Patient introuvable : " + dto.idPatient());
        }

        if (dto.typeIntervention() == TypeIntervention.AMBULANCE
                && (dto.adresseIntervention() == null || dto.adresseIntervention().isBlank())) {
            throw new BadRequestException(
                    "REQUETE_INVALIDE",
                    "L'adresse d'intervention est obligatoire lorsque le type est AMBULANCE"
            );
        }

        OffsetDateTime maintenant = OffsetDateTime.now(ZoneOffset.UTC);
        Long idRendezVous = null;

        if (dto.typeIntervention() == TypeIntervention.CONSULTATION_URGENCE) {
            Creneau creneau = creneauRepository
                    .findFirstByStatutAndDebutAfterOrderByDebutAsc(StatutCreneau.LIBRE, maintenant)
                    .orElseThrow(() -> new BusinessConflictException(
                            "AUCUN_CRENEAU_URGENCE",
                            "Aucun creneau libre disponible pour une consultation d'urgence"
                    ));

            creneau.setStatut(StatutCreneau.OCCUPE);
            creneauRepository.save(creneau);

            String motif = (dto.motif() != null && !dto.motif().isBlank())
                    ? dto.motif()
                    : "Consultation d'urgence";
            RendezVous rdv = new RendezVous(
                    dto.idPatient(),
                    creneau.getId(),
                    creneau.getIdPraticien(),
                    creneau.getDebut(),
                    creneau.getFin(),
                    motif,
                    StatutRendezVous.CONFIRME,
                    true
            );
            idRendezVous = rendezVousRepository.save(rdv).getId();
        }

        NiveauGravite gravite = mapGravite(dto.niveauGravite());
        InterventionUrgence intervention = new InterventionUrgence(
                dto.idPatient(),
                dto.typeIntervention(),
                gravite,
                StatutIntervention.EN_COURS,
                idRendezVous,
                dto.motif(),
                dto.adresseIntervention(),
                maintenant
        );

        return toDto(interventionUrgenceRepository.save(intervention));
    }

    @Transactional(readOnly = true)
    public InterventionUrgenceDto consulter(Long idIntervention) {
        InterventionUrgence intervention = interventionUrgenceRepository.findById(idIntervention)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "INTERVENTION_INTROUVABLE",
                        "Intervention d'urgence introuvable : " + idIntervention
                ));
        return toDto(intervention);
    }

    private NiveauGravite mapGravite(NiveauGraviteRequete gravite) {
        return switch (gravite) {
            case WARNING -> NiveauGravite.ELEVE;
            case CRITICAL -> NiveauGravite.CRITIQUE;
        };
    }

    private InterventionUrgenceDto toDto(InterventionUrgence i) {
        return new InterventionUrgenceDto(
                i.getId(),
                i.getIdPatient(),
                i.getTypeIntervention(),
                i.getNiveauGravite(),
                i.getStatut(),
                i.getIdRendezVous(),
                i.getDateCreation()
        );
    }
}
