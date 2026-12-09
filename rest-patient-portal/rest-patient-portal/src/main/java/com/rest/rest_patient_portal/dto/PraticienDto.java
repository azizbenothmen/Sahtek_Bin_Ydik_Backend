package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Praticien", description = "Informations d'un praticien")
public record PraticienDto(
        @Schema(example = "DR-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String id,
        @Schema(example = "Ben Ali", requiredMode = Schema.RequiredMode.REQUIRED)
        String nom,
        @Schema(example = "Sami", requiredMode = Schema.RequiredMode.REQUIRED)
        String prenom,
        @Schema(example = "Cardiologie", requiredMode = Schema.RequiredMode.REQUIRED)
        String specialite,
        @Schema(example = "Service de Cardiologie")
        String serviceHospitalier
) {
}
