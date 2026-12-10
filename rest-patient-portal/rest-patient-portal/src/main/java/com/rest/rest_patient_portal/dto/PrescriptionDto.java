package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "Prescription", description = "Ordonnance medicale en lecture seule")
public record PrescriptionDto(
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(example = "10000001", pattern = "^[0-9]{8}$", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPatient,
        @Schema(example = "DR-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String idPraticien,
        @Schema(example = "2026-12-01", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate datePrescription,
        List<MedicamentDto> medicaments,
        List<String> examens
) {
}
