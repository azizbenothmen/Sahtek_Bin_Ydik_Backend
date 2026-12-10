package com.soap.soap_patient_record.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

// Ligne calculee d'une feuille de soins : acte cote en lettre-cle + part assurance / patient (LigneActeType du XSD)
@Entity
public class LigneActe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private FeuilleDeSoins feuille;

    private String codeActe;          // ex: C1, K50, B30 (lettres-cles CNAM)
    private String libelle;
    private BigDecimal tarifReference;
    private BigDecimal tauxRemboursement; // 50, 80 ou 100
    private BigDecimal partAssurance;
    private BigDecimal partPatient;

    public LigneActe() {
    }

    public LigneActe(String codeActe, String libelle, BigDecimal tarifReference, BigDecimal tauxRemboursement) {
        this.codeActe = codeActe;
        this.libelle = libelle;
        this.tarifReference = tarifReference;
        this.tauxRemboursement = tauxRemboursement;
    }

    public Long getId() {
        return id;
    }

    public FeuilleDeSoins getFeuille() {
        return feuille;
    }

    public void setFeuille(FeuilleDeSoins feuille) {
        this.feuille = feuille;
    }

    public String getCodeActe() {
        return codeActe;
    }

    public String getLibelle() {
        return libelle;
    }

    public BigDecimal getTarifReference() {
        return tarifReference;
    }

    public BigDecimal getTauxRemboursement() {
        return tauxRemboursement;
    }

    public BigDecimal getPartAssurance() {
        return partAssurance;
    }

    public void setPartAssurance(BigDecimal partAssurance) {
        this.partAssurance = partAssurance;
    }

    public BigDecimal getPartPatient() {
        return partPatient;
    }

    public void setPartPatient(BigDecimal partPatient) {
        this.partPatient = partPatient;
    }
}
