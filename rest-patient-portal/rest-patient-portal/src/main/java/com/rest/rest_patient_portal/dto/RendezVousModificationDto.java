package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "RendezVousModification", description = "Donnees de modification d'un rendez-vous")
public record RendezVousModificationDto(
        @Schema(example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "L'identifiant du nouveau creneau est obligatoire")
        Long idCreneau,

        @Schema(example = "Changement d'horaire", maxLength = 255)
        @Size(max = 255, message = "Le motif ne peut pas depasser 255 caracteres")
        String motif
) {
}
