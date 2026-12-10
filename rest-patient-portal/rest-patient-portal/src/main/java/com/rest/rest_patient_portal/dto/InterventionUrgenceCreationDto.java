package com.rest.rest_patient_portal.dto;

import com.rest.rest_patient_portal.model.NiveauGraviteRequete;
import com.rest.rest_patient_portal.model.TypeIntervention;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "InterventionUrgenceCreation", description = "Demande d'intervention d'urgence")
public record InterventionUrgenceCreationDto(
        @Schema(example = "P-0003", pattern = "^P-[0-9]{4}", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'identifiant du patient est obligatoire")
        @Pattern(regexp = "^P-[0-9]{4}", message = "L'identifiant patient doit contenir format P-XXXX (ex: P-0001)")
        String idPatient,

        @Schema(example = "AMBULANCE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le type d'intervention est obligatoire")
        TypeIntervention typeIntervention,

        @Schema(example = "CRITICAL", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le niveau de gravite est obligatoire")
        NiveauGraviteRequete niveauGravite,

        @Schema(example = "Frequence cardiaque critique detectee par capteur")
        String motif,

        @Schema(example = "12 rue de la Liberte, Tunis", description = "Obligatoire si le type est AMBULANCE")
        String adresseIntervention
) {
}
