package com.rest.rest_patient_portal.dto;

import com.rest.rest_patient_portal.model.NiveauGraviteRequete;
import com.rest.rest_patient_portal.model.TypeIntervention;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "InterventionUrgenceCreation", description = "Demande d'intervention d'urgence")
public record InterventionUrgenceCreationDto(
        @Schema(example = "10000003", pattern = "^[0-9]{8}$", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'identifiant du patient est obligatoire")
        @Pattern(regexp = "^[0-9]{8}$", message = "L'identifiant patient doit contenir exactement 8 chiffres")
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
