package com.rest.rest_patient_portal.controller;

import com.rest.rest_patient_portal.dto.ErreurDto;
import com.rest.rest_patient_portal.dto.PrescriptionDto;
import com.rest.rest_patient_portal.service.PrescriptionService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/prescriptions")
@Tag(name = "Prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    @Operation(summary = "Lister l'historique des prescriptions d'un patient")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Prescriptions du patient"),
            @ApiResponse(responseCode = "404", description = "Patient introuvable",
                    content = @Content(schema = @Schema(implementation = ErreurDto.class)))
    })
    public List<PrescriptionDto> listerParPatient(@RequestParam String idPatient) {
        return prescriptionService.listerParPatient(idPatient);
    }
}
