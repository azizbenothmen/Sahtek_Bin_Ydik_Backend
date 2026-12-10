package com.rest.rest_patient_portal.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Portail Patient et Prise de Rendez-vous",
                version = "1.0.0",
                description = "Service REST du portail patient. Permet de consulter les praticiens et creneaux, "
                        + "gerer les rendez-vous, consulter les prescriptions, mettre a jour le profil "
                        + "et declencher une intervention d'urgence."
        ),
        servers = {
                @Server(url = "http://localhost:8002", description = "Serveur local")
        },
        tags = {
                @Tag(name = "Praticiens", description = "Consultation des praticiens"),
                @Tag(name = "Creneaux", description = "Consultation des creneaux de rendez-vous"),
                @Tag(name = "Rendez-vous", description = "Prise, modification et annulation de rendez-vous"),
                @Tag(name = "Patients", description = "Profil et coordonnees du patient"),
                @Tag(name = "Prescriptions", description = "Historique des ordonnances (lecture seule)"),
                @Tag(name = "Urgences", description = "Creneau d'urgence ou envoi d'ambulance")
        },
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
