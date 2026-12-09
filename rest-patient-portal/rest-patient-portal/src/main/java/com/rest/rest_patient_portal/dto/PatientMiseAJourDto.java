package com.rest.rest_patient_portal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(
        name = "PatientMiseAJour",
        description = "Coordonnees modifiables du patient (au moins un champ requis)"
)
public record PatientMiseAJourDto(
        @Schema(example = "+21620123456", pattern = "^\\+?[0-9]{8,15}$")
        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Le numero de telephone doit contenir entre 8 et 15 chiffres")
        String telephone,

        @Schema(example = "amira.trabelsi@example.tn")
        @Email(message = "L'adresse email est invalide")
        String email,

        @Schema(example = "18 avenue Habib Bourguiba, Tunis", maxLength = 255)
        @Size(max = 255, message = "L'adresse ne peut pas depasser 255 caracteres")
        String adresse
) {
}
