package com.rest.rest_patient_portal.dto;

import com.rest.rest_patient_portal.model.NiveauGravite;
import com.rest.rest_patient_portal.model.StatutIntervention;
import com.rest.rest_patient_portal.model.TypeIntervention;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(name = "InterventionUrgence", description = "Intervention d'urgence creee")
public record InterventionUrgenceDto(
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(example = "10000003", pattern = "^[0-9]{8}$", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPatient,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        TypeIntervention typeIntervention,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        NiveauGravite niveauGravite,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        StatutIntervention statut,
        @Schema(description = "Renseigne si une consultation d'urgence a ete reservee")
        Long idRendezVous,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime dateCreation
) {
}
