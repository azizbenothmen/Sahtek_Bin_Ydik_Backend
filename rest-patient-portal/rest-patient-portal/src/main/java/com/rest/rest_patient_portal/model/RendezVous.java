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
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String idPatient;

    @Column(nullable = false)
    private Long idCreneau;

    @Column(nullable = false)
    private String idPraticien;

    @Column(nullable = false)
    private OffsetDateTime debut;

    @Column(nullable = false)
    private OffsetDateTime fin;

    @Column(length = 255)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRendezVous statut;

    @Column(nullable = false)
    private boolean urgent;

    public RendezVous() {
    }

    public RendezVous(String idPatient, Long idCreneau, String idPraticien, OffsetDateTime debut, OffsetDateTime fin,
                      String motif, StatutRendezVous statut, boolean urgent) {
        this.idPatient = idPatient;
        this.idCreneau = idCreneau;
        this.idPraticien = idPraticien;
        this.debut = debut;
        this.fin = fin;
        this.motif = motif;
        this.statut = statut;
        this.urgent = urgent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(String idPatient) {
        this.idPatient = idPatient;
    }

    public Long getIdCreneau() {
        return idCreneau;
    }

    public void setIdCreneau(Long idCreneau) {
        this.idCreneau = idCreneau;
    }

    public String getIdPraticien() {
        return idPraticien;
    }

    public void setIdPraticien(String idPraticien) {
        this.idPraticien = idPraticien;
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

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public StatutRendezVous getStatut() {
        return statut;
    }

    public void setStatut(StatutRendezVous statut) {
        this.statut = statut;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }
}
