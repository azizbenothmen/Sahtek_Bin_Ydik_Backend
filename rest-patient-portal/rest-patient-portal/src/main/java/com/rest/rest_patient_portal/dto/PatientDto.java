package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(name = "Patient", description = "Profil et coordonnees du patient")
public record PatientDto(
        @Schema(example = "10000001", pattern = "^[0-9]{8}$", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPatient,
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Trabelsi", requiredMode = Schema.RequiredMode.REQUIRED)
        String nom,
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "Amira", requiredMode = Schema.RequiredMode.REQUIRED)
        String prenom,
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1990-05-14", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate dateNaissance,
        @Schema(example = "+21620123456")
        String telephone,
        @Schema(example = "amira.trabelsi@example.tn")
        String email,
        @Schema(example = "12 rue de la Liberte, Tunis")
        String adresse
) {
}
