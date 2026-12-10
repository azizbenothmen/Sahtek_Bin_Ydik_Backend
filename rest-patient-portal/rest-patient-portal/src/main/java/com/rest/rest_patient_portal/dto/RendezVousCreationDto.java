package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "RendezVousCreation", description = "Donnees de creation d'un rendez-vous")
public record RendezVousCreationDto(
        @Schema(example = "P-0001", pattern = "^P-[0-9]{4}", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'identifiant du patient est obligatoire")
        @Pattern(regexp = "^P-[0-9]{4}", message = "L'identifiant patient doit contenir format P-XXXX (ex: P-0001)")
        String idPatient,

        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "L'identifiant du creneau est obligatoire")
        Long idCreneau,

        @Schema(example = "Controle annuel", maxLength = 255)
        @Size(max = 255, message = "Le motif ne peut pas depasser 255 caracteres")
        String motif
) {
}
