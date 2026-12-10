package com.soap.soap_patient_record.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

// Evenement de l'historique medical certifie du patient (EvenementHistoriqueType du XSD)
@Entity
public class EvenementHistorique {

    public enum TypeEvenement {
        CONSULTATION,
        ACTE,
        HOSPITALISATION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String idPatient;
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private TypeEvenement type;

    private String description;
    private String idPraticien;
    private String numeroFeuille; // renseigne si l'evenement correspond a une feuille de soins emise

    public EvenementHistorique() {
    }

    public EvenementHistorique(String idPatient, LocalDate date, TypeEvenement type,
                               String description, String idPraticien) {
        this.idPatient = idPatient;
        this.date = date;
        this.type = type;
        this.description = description;
        this.idPraticien = idPraticien;
    }

    public Long getId() {
        return id;
    }

    public String getIdPatient() {
        return idPatient;
    }

    public LocalDate getDate() {
        return date;
    }

    public TypeEvenement getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getIdPraticien() {
        return idPraticien;
    }

    public String getNumeroFeuille() {
        return numeroFeuille;
    }

    public void setNumeroFeuille(String numeroFeuille) {
        this.numeroFeuille = numeroFeuille;
    }
}
