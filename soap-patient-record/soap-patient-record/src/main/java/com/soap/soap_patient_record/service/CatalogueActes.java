package com.soap.soap_patient_record.service;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

// Nomenclature des actes medicaux cotes en lettres-cles (cotation CNAM) avec tarif de reference en dinars.
@Component
public class CatalogueActes {

    public record ActeCote(String libelle, BigDecimal tarifReference) {
    }

    private static final Map<String, ActeCote> ACTES = Map.of(
            "C1", new ActeCote("Consultation de medecin generaliste", new BigDecimal("30.000")),
            "CS1", new ActeCote("Consultation de medecin specialiste", new BigDecimal("60.000")),
            "K50", new ActeCote("Acte technique avec materiel (soins)", new BigDecimal("80.000")),
            "B30", new ActeCote("Bilan biologique", new BigDecimal("45.000")),
            "AMB1", new ActeCote("Transport sanitaire - ambulance", new BigDecimal("100.000")),
            "H1", new ActeCote("Hospitalisation - journee", new BigDecimal("250.000"))
    );

    public ActeCote trouver(String codeActe) {
        return ACTES.get(codeActe);
    }

    public boolean existe(String codeActe) {
        return ACTES.containsKey(codeActe);
    }
}
