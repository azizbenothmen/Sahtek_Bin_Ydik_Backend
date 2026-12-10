package com.soap.soap_patient_record.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import java.time.LocalDate;

// Dossier patient informatise (partie "Patient" du XSD : PatientType)
@Entity
public class DossierPatient {

    @Id
    private String id; // format commun P-XXXX (ex: P-0001)

    private String nom;
    private String prenom;
    private LocalDate dateNaissance;

    @OneToOne(mappedBy = "patient", cascade = CascadeType.ALL)
    private Couverture couverture;

    public DossierPatient() {
    }

    public DossierPatient(String id, String nom, String prenom, LocalDate dateNaissance) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Couverture getCouverture() {
        return couverture;
    }

    public void setCouverture(Couverture couverture) {
        this.couverture = couverture;
    }
}
