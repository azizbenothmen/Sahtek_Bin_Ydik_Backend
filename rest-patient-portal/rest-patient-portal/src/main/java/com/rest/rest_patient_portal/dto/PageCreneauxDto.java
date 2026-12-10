package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "PageCreneaux", description = "Page de creneaux libres")
public record PageCreneauxDto(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        List<CreneauDto> contenu,
        @Schema(example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
        int page,
        @Schema(example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
        int taille,
        @Schema(example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        long total
) {
}
