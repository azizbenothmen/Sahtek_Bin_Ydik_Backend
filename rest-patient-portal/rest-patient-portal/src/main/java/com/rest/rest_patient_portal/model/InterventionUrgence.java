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
@Table(name = "interventions_urgence")
public class InterventionUrgence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String idPatient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeIntervention typeIntervention;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NiveauGravite niveauGravite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutIntervention statut;

    private Long idRendezVous;

    private String motif;

    private String adresseIntervention;

    @Column(nullable = false)
    private OffsetDateTime dateCreation;

    public InterventionUrgence() {
    }

    public InterventionUrgence(String idPatient, TypeIntervention typeIntervention, NiveauGravite niveauGravite,
                               StatutIntervention statut, Long idRendezVous, String motif,
                               String adresseIntervention, OffsetDateTime dateCreation) {
        this.idPatient = idPatient;
        this.typeIntervention = typeIntervention;
        this.niveauGravite = niveauGravite;
        this.statut = statut;
        this.idRendezVous = idRendezVous;
        this.motif = motif;
        this.adresseIntervention = adresseIntervention;
        this.dateCreation = dateCreation;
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

    public TypeIntervention getTypeIntervention() {
        return typeIntervention;
    }

    public void setTypeIntervention(TypeIntervention typeIntervention) {
        this.typeIntervention = typeIntervention;
    }

    public NiveauGravite getNiveauGravite() {
        return niveauGravite;
    }

    public void setNiveauGravite(NiveauGravite niveauGravite) {
        this.niveauGravite = niveauGravite;
    }

    public StatutIntervention getStatut() {
        return statut;
    }

    public void setStatut(StatutIntervention statut) {
        this.statut = statut;
    }

    public Long getIdRendezVous() {
        return idRendezVous;
    }

    public void setIdRendezVous(Long idRendezVous) {
        this.idRendezVous = idRendezVous;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getAdresseIntervention() {
        return adresseIntervention;
    }

    public void setAdresseIntervention(String adresseIntervention) {
        this.adresseIntervention = adresseIntervention;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
