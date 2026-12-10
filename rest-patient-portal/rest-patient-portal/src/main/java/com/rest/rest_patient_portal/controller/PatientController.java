package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.PatientDto;
import com.rest.rest_patient_portal.dto.PatientMiseAJourDto;
import com.rest.rest_patient_portal.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/patients")
@Tag(name = "Patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/{idPatient}")
    @Operation(summary = "Consulter le profil d'un patient")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil du patient"),
            @ApiResponse(responseCode = "404", description = "Patient introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public PatientDto consulterProfil(@PathVariable String idPatient) {
        return patientService.consulterProfil(idPatient);
    }

    @PatchMapping("/{idPatient}")
    @Operation(summary = "Mettre a jour le profil",
            description = "Mise a jour partielle : seuls les champs fournis (telephone, email, adresse) sont modifies.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil mis a jour"),
            @ApiResponse(responseCode = "400", description = "Requete invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "404", description = "Patient introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public PatientDto mettreAJourProfil(@PathVariable String idPatient,
                                        @Valid @RequestBody PatientMiseAJourDto dto) {
        return patientService.mettreAJourProfil(idPatient, dto);
    }
}
