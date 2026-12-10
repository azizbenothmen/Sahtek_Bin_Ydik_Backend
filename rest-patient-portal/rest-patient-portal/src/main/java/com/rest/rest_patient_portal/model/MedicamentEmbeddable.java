package com.rest.rest_patient_portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class MedicamentEmbeddable {

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String posologie;

    private Integer dureeJours;

    public MedicamentEmbeddable() {
    }

    public MedicamentEmbeddable(String nom, String posologie, Integer dureeJours) {
        this.nom = nom;
        this.posologie = posologie;
        this.dureeJours = dureeJours;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public Integer getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(Integer dureeJours) {
        this.dureeJours = dureeJours;
    }
}
