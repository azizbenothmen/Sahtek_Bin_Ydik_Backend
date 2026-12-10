package com.rest.rest_patient_portal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "creneaux")
public class Creneau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String idPraticien;

    private String specialite;

    @Column(nullable = false)
    private OffsetDateTime debut;

    @Column(nullable = false)
    private OffsetDateTime fin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCreneau statut;

    public Creneau() {
    }

    public Creneau(String idPraticien, String specialite, OffsetDateTime debut, OffsetDateTime fin, StatutCreneau statut) {
        this.idPraticien = idPraticien;
        this.specialite = specialite;
        this.debut = debut;
        this.fin = fin;
        this.statut = statut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdPraticien() {
        return idPraticien;
    }

    public void setIdPraticien(String idPraticien) {
        this.idPraticien = idPraticien;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public OffsetDateTime getDebut() {
        return debut;
    }

    public void setDebut(OffsetDateTime debut) {
        this.debut = debut;
    }

    public OffsetDateTime getFin() {
        return fin;
    }

    public void setFin(OffsetDateTime fin) {
        this.fin = fin;
    }

    public StatutCreneau getStatut() {
        return statut;
    }

    public void setStatut(StatutCreneau statut) {
        this.statut = statut;
    }
}
