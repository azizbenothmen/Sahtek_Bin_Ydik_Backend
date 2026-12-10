package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.InterventionUrgenceCreationDto;
import com.rest.rest_patient_portal.dto.InterventionUrgenceDto;
import com.rest.rest_patient_portal.service.InterventionUrgenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Point d'entree de l'orchestrateur pour le scenario d'urgence :
// une alerte critique declenche une consultation d'urgence ou une ambulance.
@RestController
@RequestMapping("/api/v1/interventions")
@Tag(name = "Interventions d'urgence")
public class InterventionUrgenceController {

    private final InterventionUrgenceService interventionUrgenceService;

    public InterventionUrgenceController(InterventionUrgenceService interventionUrgenceService) {
        this.interventionUrgenceService = interventionUrgenceService;
    }

    @PostMapping
    @Operation(summary = "Declencher une intervention d'urgence",
            description = "Reserve automatiquement le premier creneau libre (CONSULTATION_URGENCE) "
                    + "ou enregistre un envoi d'ambulance (adresse obligatoire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention declenchee"),
            @ApiResponse(responseCode = "400", description = "Requete invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "404", description = "Patient introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "409", description = "Aucun creneau libre pour une consultation d'urgence",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public InterventionUrgenceDto declencher(@Valid @RequestBody InterventionUrgenceCreationDto dto) {
        return interventionUrgenceService.declencher(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une intervention d'urgence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Intervention trouvee"),
            @ApiResponse(responseCode = "404", description = "Intervention introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public InterventionUrgenceDto consulter(@PathVariable Long id) {
        return interventionUrgenceService.consulter(id);
    }
}
