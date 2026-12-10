package com.soap.soap_patient_record.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Feuille de soins certifiee emise par le service (FeuilleDeSoinsType du XSD)
@Entity
public class FeuilleDeSoins {

    public enum StatutFeuille {
        CERTIFIEE,
        ANNULEE
    }

    @Id
    private String numeroFeuille; // ex: "FS-2026-0001"

    private String idPatient;
    private String idPraticien;
    private LocalDateTime dateEmission;

    private BigDecimal totalTarif;
    private BigDecimal totalAssurance;
    private BigDecimal totalPatient;

    @Enumerated(EnumType.STRING)
    private StatutFeuille statut;

    @OneToMany(mappedBy = "feuille", cascade = CascadeType.ALL)
    private List<LigneActe> lignes = new ArrayList<>();

    public FeuilleDeSoins() {
    }

    public FeuilleDeSoins(String numeroFeuille, String idPatient, String idPraticien, LocalDateTime dateEmission) {
        this.numeroFeuille = numeroFeuille;
        this.idPatient = idPatient;
        this.idPraticien = idPraticien;
        this.dateEmission = dateEmission;
        this.statut = StatutFeuille.CERTIFIEE;
    }

    public String getNumeroFeuille() {
        return numeroFeuille;
    }

    public String getIdPatient() {
        return idPatient;
    }

    public String getIdPraticien() {
        return idPraticien;
    }

    public LocalDateTime getDateEmission() {
        return dateEmission;
    }

    public BigDecimal getTotalTarif() {
        return totalTarif;
    }

    public void setTotalTarif(BigDecimal totalTarif) {
        this.totalTarif = totalTarif;
    }

    public BigDecimal getTotalAssurance() {
        return totalAssurance;
    }

    public void setTotalAssurance(BigDecimal totalAssurance) {
        this.totalAssurance = totalAssurance;
    }

    public BigDecimal getTotalPatient() {
        return totalPatient;
    }

    public void setTotalPatient(BigDecimal totalPatient) {
        this.totalPatient = totalPatient;
    }

    public StatutFeuille getStatut() {
        return statut;
    }

    public void setStatut(StatutFeuille statut) {
        this.statut = statut;
    }

    public List<LigneActe> getLignes() {
        return lignes;
    }

    public void ajouterLigne(LigneActe ligne) {
        lignes.add(ligne);
        ligne.setFeuille(this);
    }
}
