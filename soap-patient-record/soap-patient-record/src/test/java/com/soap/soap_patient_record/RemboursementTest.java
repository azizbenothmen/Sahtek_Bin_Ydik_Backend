package com.soap.soap_patient_record;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.soap.soap_patient_record.service.Remboursement;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

// Test unitaire du calcul de prise en charge (taux CNAM 80 / 50 / 100).
class RemboursementTest {

    @Test
    void taux80PartAssuranceEtPatient() {
        Remboursement.Parts parts = Remboursement.calculer(new BigDecimal("30.000"), new BigDecimal("80"));
        assertEquals(new BigDecimal("24.000"), parts.partAssurance());
        assertEquals(new BigDecimal("6.000"), parts.partPatient());
    }

    @Test
    void taux50PartAssuranceEtPatient() {
        Remboursement.Parts parts = Remboursement.calculer(new BigDecimal("45.000"), new BigDecimal("50"));
        assertEquals(new BigDecimal("22.500"), parts.partAssurance());
        assertEquals(new BigDecimal("22.500"), parts.partPatient());
    }

    @Test
    void taux100PriseEnChargeTotale() {
        Remboursement.Parts parts = Remboursement.calculer(new BigDecimal("100.000"), new BigDecimal("100"));
        assertEquals(new BigDecimal("100.000"), parts.partAssurance());
        assertEquals(new BigDecimal("0.000"), parts.partPatient());
    }

    @Test
    void arrondiADecimales3() {
        Remboursement.Parts parts = Remboursement.calculer(new BigDecimal("80.000"), new BigDecimal("80"));
        assertEquals(new BigDecimal("64.000"), parts.partAssurance());
        assertEquals(new BigDecimal("16.000"), parts.partPatient());
    }
}
