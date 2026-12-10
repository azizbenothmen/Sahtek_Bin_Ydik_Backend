package com.rest.rest_patient_portal.dto;

import com.rest.rest_patient_portal.model.StatutRendezVous;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(name = "RendezVous", description = "Rendez-vous medical")
public record RendezVousDto(
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(example = "P-0001", pattern = "^P-[0-9]{4}", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPatient,
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long idCreneau,
        @Schema(example = "DR-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPraticien,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime debut,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime fin,
        @Schema(example = "Controle annuel")
        String motif,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        StatutRendezVous statut,
        @Schema(defaultValue = "false")
        boolean urgent
) {
}
