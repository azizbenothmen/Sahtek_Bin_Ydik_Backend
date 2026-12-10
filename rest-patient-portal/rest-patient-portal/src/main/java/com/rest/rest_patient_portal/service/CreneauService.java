package com.rest.rest_patient_portal.service;

import com.rest.rest_patient_portal.dto.CreneauDto;
import com.rest.rest_patient_portal.dto.PageCreneauxDto;
import com.rest.rest_patient_portal.exception.BadRequestException;
import com.rest.rest_patient_portal.model.Creneau;
import com.rest.rest_patient_portal.model.StatutCreneau;
import com.rest.rest_patient_portal.repository.CreneauRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CreneauService {

    private final CreneauRepository creneauRepository;

    public CreneauService(CreneauRepository creneauRepository) {
        this.creneauRepository = creneauRepository;
    }

    public PageCreneauxDto listerCreneauxLibres(
            String idPraticien,
            String specialite,
            LocalDate dateDebut,
            LocalDate dateFin,
            int page,
            int taille
    ) {
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin)) {
            throw new BadRequestException("REQUETE_INVALIDE", "dateDebut doit etre anterieure ou egale a dateFin");
        }

        OffsetDateTime maintenant = OffsetDateTime.now(ZoneOffset.UTC);
        Specification<Creneau> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("statut"), StatutCreneau.LIBRE));
            predicates.add(cb.greaterThan(root.get("debut"), maintenant));

            if (idPraticien != null && !idPraticien.isBlank()) {
                predicates.add(cb.equal(root.get("idPraticien"), idPraticien.trim()));
            }
            if (specialite != null && !specialite.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("specialite")), specialite.trim().toLowerCase()));
            }
            if (dateDebut != null) {
                OffsetDateTime debutBorne = dateDebut.atStartOfDay().atOffset(ZoneOffset.UTC);
                predicates.add(cb.greaterThanOrEqualTo(root.get("debut"), debutBorne));
            }
            if (dateFin != null) {
                OffsetDateTime finBorne = dateFin.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC).minusNanos(1);
                predicates.add(cb.lessThanOrEqualTo(root.get("debut"), finBorne));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        PageRequest pageable = PageRequest.of(page, taille, Sort.by(Sort.Direction.ASC, "debut"));
        Page<Creneau> resultat = creneauRepository.findAll(spec, pageable);

        return new PageCreneauxDto(
                resultat.getContent().stream().map(this::toDto).toList(),
                resultat.getNumber(),
                resultat.getSize(),
                resultat.getTotalElements()
        );
    }

    private CreneauDto toDto(Creneau c) {
        return new CreneauDto(
                c.getId(),
                c.getIdPraticien(),
                c.getSpecialite(),
                c.getDebut(),
                c.getFin(),
                c.getStatut()
        );
    }
}
