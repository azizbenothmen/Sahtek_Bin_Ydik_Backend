package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.RendezVousCreationDto;
import com.rest.rest_patient_portal.dto.RendezVousDto;
import com.rest.rest_patient_portal.dto.RendezVousModificationDto;
import com.rest.rest_patient_portal.model.StatutRendezVous;
import com.rest.rest_patient_portal.service.RendezVousService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rendez-vous")
@Tag(name = "Rendez-vous")
public class RendezVousController {

    private final RendezVousService rendezVousService;

    public RendezVousController(RendezVousService rendezVousService) {
        this.rendezVousService = rendezVousService;
    }

    @GetMapping
    @Operation(summary = "Lister les rendez-vous d'un patient")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rendez-vous du patient"),
            @ApiResponse(responseCode = "404", description = "Patient introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public List<RendezVousDto> listerParPatient(
            @RequestParam String idPatient,
            @RequestParam(required = false) StatutRendezVous statut
    ) {
        return rendezVousService.listerParPatient(idPatient, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un rendez-vous")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rendez-vous trouve"),
            @ApiResponse(responseCode = "404", description = "Rendez-vous introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public RendezVousDto consulter(@PathVariable Long id) {
        return rendezVousService.consulter(id);
    }

    @PostMapping
    @Operation(summary = "Prendre un rendez-vous", description = "Reserve un creneau libre et confirme le rendez-vous.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rendez-vous confirme"),
            @ApiResponse(responseCode = "400", description = "Requete invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "404", description = "Patient ou creneau introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "409", description = "Creneau deja occupe ou passe",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public RendezVousDto creer(@Valid @RequestBody RendezVousCreationDto dto) {
        return rendezVousService.creer(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un rendez-vous", description = "Deplace le rendez-vous vers un autre creneau libre et/ou change le motif.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rendez-vous modifie"),
            @ApiResponse(responseCode = "400", description = "Requete invalide",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "404", description = "Rendez-vous ou creneau introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "409", description = "Rendez-vous non modifiable ou creneau deja pris",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public RendezVousDto modifier(@PathVariable Long id, @Valid @RequestBody RendezVousModificationDto dto) {
        return rendezVousService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler un rendez-vous", description = "Passe le rendez-vous en ANNULE et libere le creneau.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rendez-vous annule"),
            @ApiResponse(responseCode = "404", description = "Rendez-vous introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class))),
            @ApiResponse(responseCode = "409", description = "Rendez-vous deja annule ou termine",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public RendezVousDto annuler(@PathVariable Long id) {
        return rendezVousService.annuler(id);
    }
}
