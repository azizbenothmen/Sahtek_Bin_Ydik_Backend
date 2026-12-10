package com.rest.rest_patient_portal.dto;

import com.rest.rest_patient_portal.model.StatutCreneau;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(name = "Creneau", description = "Creneau horaire de consultation")
public record CreneauDto(
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(example = "DR-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPraticien,
        @Schema(example = "Cardiologie")
        String specialite,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime debut,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime fin,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        StatutCreneau statut
) {
}
