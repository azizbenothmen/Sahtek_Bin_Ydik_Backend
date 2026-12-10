package com.soap.soap_patient_record.exception;

// Erreur metier du service SOAP, traduite en fault <ErreurMetier> (code / message / details) par l'endpoint.
public class ErreurMetierException extends RuntimeException {

    public static final String PATIENT_INCONNU = "PATIENT_INCONNU";
    public static final String ACTE_INCONNU = "ACTE_INCONNU";
    public static final String FEUILLE_INTROUVABLE = "FEUILLE_INTROUVABLE";
    public static final String DROITS_REFUSES = "DROITS_REFUSES";
    public static final String AUTH_ECHOUEE = "AUTHENTIFICATION_ECHOUEE";

    private final String code;
    private final String details;

    public ErreurMetierException(String code, String message, String details) {
        super(message);
        this.code = code;
        this.details = details;
    }

    public ErreurMetierException(String code, String message) {
        this(code, message, null);
    }

    public String getCode() {
        return code;
    }

    public String getDetails() {
        return details;
    }
}
