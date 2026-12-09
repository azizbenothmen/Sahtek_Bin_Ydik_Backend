package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Erreur", description = "Structure standardisee d'erreur REST")
public record ErreurDto(
        @Schema(example = "CRENEAU_DEJA_PRIS", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(example = "Le creneau selectionne est deja occupe.", requiredMode = Schema.RequiredMode.REQUIRED)
        String message,
        @Schema(example = "Creneau id=42")
        String details
) {
}
