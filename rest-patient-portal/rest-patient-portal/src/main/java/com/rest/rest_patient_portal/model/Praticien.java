package com.rest.rest_patient_portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "praticiens")
public class Praticien {

    @Id
    @Column(length = 32)
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String specialite;

    private String serviceHospitalier;

    public Praticien() {
    }

    public Praticien(String id, String nom, String prenom, String specialite, String serviceHospitalier) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.serviceHospitalier = serviceHospitalier;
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getServiceHospitalier() {
        return serviceHospitalier;
    }

    public void setServiceHospitalier(String serviceHospitalier) {
        this.serviceHospitalier = serviceHospitalier;
    }
}
