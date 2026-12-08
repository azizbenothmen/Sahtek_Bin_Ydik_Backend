package com.rest.rest_patient_portal.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String idPatient;

    @Column(nullable = false)
    private String idPraticien;

    @Column(nullable = false)
    private LocalDate datePrescription;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "prescription_medicaments", joinColumns = @JoinColumn(name = "prescription_id"))
    @OrderColumn(name = "ordre")
    private List<MedicamentEmbeddable> medicaments = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "prescription_examens", joinColumns = @JoinColumn(name = "prescription_id"))
    @OrderColumn(name = "ordre")
    @Column(name = "examen")
    private List<String> examens = new ArrayList<>();

    public Prescription() {
    }

    public Prescription(String idPatient, String idPraticien, LocalDate datePrescription,
                        List<MedicamentEmbeddable> medicaments, List<String> examens) {
        this.idPatient = idPatient;
        this.idPraticien = idPraticien;
        this.datePrescription = datePrescription;
        this.medicaments = medicaments != null ? new ArrayList<>(medicaments) : new ArrayList<>();
        this.examens = examens != null ? new ArrayList<>(examens) : new ArrayList<>();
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

    public String getIdPraticien() {
        return idPraticien;
    }

    public void setIdPraticien(String idPraticien) {
        this.idPraticien = idPraticien;
    }

    public LocalDate getDatePrescription() {
        return datePrescription;
    }

    public void setDatePrescription(LocalDate datePrescription) {
        this.datePrescription = datePrescription;
    }

    public List<MedicamentEmbeddable> getMedicaments() {
        return medicaments;
    }

    public void setMedicaments(List<MedicamentEmbeddable> medicaments) {
        this.medicaments = medicaments;
    }

    public List<String> getExamens() {
        return examens;
    }

    public void setExamens(List<String> examens) {
        this.examens = examens;
    }
}
