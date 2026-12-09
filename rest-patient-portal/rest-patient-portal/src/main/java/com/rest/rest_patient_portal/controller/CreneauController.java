package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.PageCreneauxDto;
import com.rest.rest_patient_portal.service.CreneauService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/creneaux")
@Validated
@Tag(name = "Creneaux")
public class CreneauController {

    private final CreneauService creneauService;

    public CreneauController(CreneauService creneauService) {
        this.creneauService = creneauService;
    }

    @GetMapping
    @Operation(
            summary = "Lister les creneaux libres",
            description = "Retourne uniquement les creneaux libres et dans le futur."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Creneaux libres"),
            @ApiResponse(responseCode = "400", description = "Requete invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public PageCreneauxDto listerCreneaux(
            @RequestParam(required = false) String idPraticien,
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @Parameter(description = "Numero de page, a partir de 0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Nombre d'elements par page")
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille
    ) {
        return creneauService.listerCreneauxLibres(idPraticien, specialite, dateDebut, dateFin, page, taille);
    }
}
