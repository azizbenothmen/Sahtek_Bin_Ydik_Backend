package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.PraticienDto;
import com.rest.rest_patient_portal.service.PraticienService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/praticiens")
@Tag(name = "Praticiens")
public class PraticienController {

    private final PraticienService praticienService;

    public PraticienController(PraticienService praticienService) {
        this.praticienService = praticienService;
    }

    @GetMapping
    @Operation(summary = "Lister les praticiens")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des praticiens"),
            @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public List<PraticienDto> listerPraticiens(
            @Parameter(description = "Filtrer par specialite", example = "Cardiologie")
            @RequestParam(required = false) String specialite
    ) {
        return praticienService.lister(specialite);
    }
}
