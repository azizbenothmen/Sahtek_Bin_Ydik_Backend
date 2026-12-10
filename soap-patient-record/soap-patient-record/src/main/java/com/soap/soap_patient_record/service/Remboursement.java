package com.soap.soap_patient_record.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Calcul de la prise en charge : part assurance et part patient a partir du tarif de reference
// et du taux de remboursement (50, 80 ou 100). Methode pure, testee unitairement.
public final class Remboursement {

    public static final int ECHELLE_MONTANT = 3; // montants en dinars, 3 decimales (MontantType du XSD)

    private Remboursement() {
    }

    public record Parts(BigDecimal partAssurance, BigDecimal partPatient) {
    }

    public static Parts calculer(BigDecimal tarifReference, BigDecimal tauxRemboursement) {
        BigDecimal assurance = tarifReference
                .multiply(tauxRemboursement)
                .divide(new BigDecimal("100"), ECHELLE_MONTANT, RoundingMode.HALF_UP);
        BigDecimal patient = tarifReference.subtract(assurance).setScale(ECHELLE_MONTANT, RoundingMode.HALF_UP);
        return new Parts(assurance, patient);
    }
}
