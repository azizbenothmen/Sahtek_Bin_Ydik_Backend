package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "Medicament", description = "Ligne de medicament prescrit")
public record MedicamentDto(
        @Schema(example = "Paracetamol 1000mg", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        String nom,
        @Schema(example = "1 comprime matin et soir", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        String posologie,
        @Schema(example = "7", minimum = "1")
        @Min(1)
        Integer dureeJours
) {
}
