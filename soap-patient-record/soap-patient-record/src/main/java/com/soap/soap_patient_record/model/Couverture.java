package com.soap.soap_patient_record.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

// Couverture d'assurance CNAM rattachee a un patient (partie "Couverture" du XSD : CouvertureType)
@Entity
public class Couverture {

    public enum StatutDroits {
        ACTIF,
        EXPIRE,
        SUSPENDU
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id")
    private DossierPatient patient;

    private String numeroAffiliation; // 12 chiffres CNAM
    private String regime;            // ex: "Regime general", "Affection longue duree", "Regime reduit"

    @Enumerated(EnumType.STRING)
    private StatutDroits statutDroits;

    private LocalDate dateDebutValidite;
    private LocalDate dateFinValidite; // null = sans echeance

    public Couverture() {
    }

    public Couverture(DossierPatient patient, String numeroAffiliation, String regime,
                      StatutDroits statutDroits, LocalDate debut, LocalDate fin) {
        this.patient = patient;
        this.numeroAffiliation = numeroAffiliation;
        this.regime = regime;
        this.statutDroits = statutDroits;
        this.dateDebutValidite = debut;
        this.dateFinValidite = fin;
        patient.setCouverture(this);
    }

    public Long getId() {
        return id;
    }

    public DossierPatient getPatient() {
        return patient;
    }

    public void setPatient(DossierPatient patient) {
        this.patient = patient;
    }

    public String getNumeroAffiliation() {
        return numeroAffiliation;
    }

    public void setNumeroAffiliation(String numeroAffiliation) {
        this.numeroAffiliation = numeroAffiliation;
    }

    public String getRegime() {
        return regime;
    }

    public void setRegime(String regime) {
        this.regime = regime;
    }

    public StatutDroits getStatutDroits() {
        return statutDroits;
    }

    public void setStatutDroits(StatutDroits statutDroits) {
        this.statutDroits = statutDroits;
    }

    public LocalDate getDateDebutValidite() {
        return dateDebutValidite;
    }

    public void setDateDebutValidite(LocalDate dateDebutValidite) {
        this.dateDebutValidite = dateDebutValidite;
    }

    public LocalDate getDateFinValidite() {
        return dateFinValidite;
    }

    public void setDateFinValidite(LocalDate dateFinValidite) {
        this.dateFinValidite = dateFinValidite;
    }
}
