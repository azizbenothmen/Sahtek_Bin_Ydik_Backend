package com.soap.soap_patient_record.service;

import com.soap.soap_patient_record.exception.ErreurMetierException;
import com.soap.soap_patient_record.model.Couverture;
import com.soap.soap_patient_record.model.DossierPatient;
import com.soap.soap_patient_record.model.EvenementHistorique;
import com.soap.soap_patient_record.model.FeuilleDeSoins;
import com.soap.soap_patient_record.model.LigneActe;
import com.soap.soap_patient_record.repository.DossierPatientRepository;
import com.soap.soap_patient_record.repository.EvenementHistoriqueRepository;
import com.soap.soap_patient_record.repository.FeuilleDeSoinsRepository;
import healthCare.soap.model.ActeDemandeType;
import healthCare.soap.model.ComparerPrisesEnChargeResponse;
import healthCare.soap.model.ConsulterHistoriqueResponse;
import healthCare.soap.model.CouvertureType;
import healthCare.soap.model.DifferenceGarantieType;
import healthCare.soap.model.EmettreFeuilleDeSoinsResponse;
import healthCare.soap.model.EvenementHistoriqueType;
import healthCare.soap.model.FeuilleDeSoinsType;
import healthCare.soap.model.LigneActeType;
import healthCare.soap.model.PatientType;
import healthCare.soap.model.StatutDroitsType;
import healthCare.soap.model.TypeEvenementType;
import healthCare.soap.model.VerifierDroitsCNAMResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Logique metier du dossier patient : verification des droits CNAM, emission des feuilles de soins
// certifiees, historique medical et comparaison des prises en charge.
@Service
public class DossierPatientService {

    // Taux de prise en charge selon le regime d'affiliation (vocabulaire CNAM : 80 / 50 / 100)
    private static final Map<String, BigDecimal> TAUX_PAR_REGIME = Map.of(
            "Regime general", new BigDecimal("80"),
            "Regime reduit", new BigDecimal("50"),
            "Affection longue duree", new BigDecimal("100")
    );

    private static final BigDecimal TAUX_PAR_DEFAUT = new BigDecimal("50");

    private final DossierPatientRepository dossiers;
    private final FeuilleDeSoinsRepository feuilles;
    private final EvenementHistoriqueRepository historique;
    private final CatalogueActes catalogue;

    public DossierPatientService(DossierPatientRepository dossiers,
                                 FeuilleDeSoinsRepository feuilles, EvenementHistoriqueRepository historique,
                                 CatalogueActes catalogue) {
        this.dossiers = dossiers;
        this.feuilles = feuilles;
        this.historique = historique;
        this.catalogue = catalogue;
    }

    // ---- verifierDroitsCNAM : validation de la couverture pour un acte a une date donnee ----

    @Transactional(readOnly = true)
    public VerifierDroitsCNAMResponse verifierDroitsCNAM(String idPatient, String codeActe, LocalDate dateSoin) {
        DossierPatient patient = patientOuErreur(idPatient);
        if (!catalogue.existe(codeActe)) {
            throw new ErreurMetierException(ErreurMetierException.ACTE_INCONNU,
                    "Acte inconnu dans la nomenclature", "codeActe=" + codeActe);
        }

        LocalDate dateEffective = dateSoin != null ? dateSoin : LocalDate.now();
        VerifierDroitsCNAMResponse reponse = new VerifierDroitsCNAMResponse();
        reponse.setPatient(enPatientType(patient));
        reponse.setCouverture(patient.getCouverture() != null ? enCouvertureType(patient.getCouverture()) : null);

        String refus = motifRefus(patient.getCouverture(), dateEffective);
        if (refus != null) {
            reponse.setDroitsValides(false);
            reponse.setMotifRefus(refus);
        } else {
            reponse.setDroitsValides(true);
            reponse.setTauxRemboursement(tauxPour(patient.getCouverture()));
        }
        return reponse;
    }

    // Un droit refuse est une reponse normale (droitsValides=false + motif), pas une fault SOAP
    private String motifRefus(Couverture couverture, LocalDate date) {
        if (couverture == null) {
            return "Aucune couverture d'assurance enregistree pour ce patient";
        }
        if (couverture.getStatutDroits() != Couverture.StatutDroits.ACTIF) {
            return "Droits " + couverture.getStatutDroits().name().toLowerCase() + " aupres de la CNAM";
        }
        if (date.isBefore(couverture.getDateDebutValidite())) {
            return "Couverture non encore valide a la date du soin (" + date + ")";
        }
        if (couverture.getDateFinValidite() != null && date.isAfter(couverture.getDateFinValidite())) {
            return "Couverture expiree depuis le " + couverture.getDateFinValidite();
        }
        return null;
    }

    // ---- emettreFeuilleDeSoins : enregistrement des actes + emission de la feuille certifiee ----

    @Transactional
    public EmettreFeuilleDeSoinsResponse emettreFeuilleDeSoins(String idPatient, String idPraticien,
                                                               List<ActeDemandeType> actes) {
        DossierPatient patient = patientOuErreur(idPatient);
        if (actes == null || actes.isEmpty()) {
            throw new ErreurMetierException(ErreurMetierException.ACTE_INCONNU, "Aucun acte fourni");
        }

        String refus = motifRefus(patient.getCouverture(), LocalDate.now());
        if (refus != null) {
            throw new ErreurMetierException(ErreurMetierException.DROITS_REFUSES,
                    "Emission impossible : droits d'assurance non valides", refus);
        }

        BigDecimal taux = tauxPour(patient.getCouverture());
        BigDecimal totalTarif = BigDecimal.ZERO;
        BigDecimal totalAssurance = BigDecimal.ZERO;
        BigDecimal totalPatient = BigDecimal.ZERO;

        FeuilleDeSoins feuille = new FeuilleDeSoins(prochainNumeroFeuille(), idPatient, idPraticien,
                LocalDateTime.now());

        for (ActeDemandeType acte : actes) {
            CatalogueActes.ActeCote cote = catalogue.trouver(acte.getCodeActe());
            if (cote == null) {
                throw new ErreurMetierException(ErreurMetierException.ACTE_INCONNU,
                        "Acte inconnu dans la nomenclature", "codeActe=" + acte.getCodeActe());
            }
            LigneActe ligne = new LigneActe(acte.getCodeActe(), cote.libelle(), cote.tarifReference(), taux);
            Remboursement.Parts parts = Remboursement.calculer(cote.tarifReference(), taux);
            ligne.setPartAssurance(parts.partAssurance());
            ligne.setPartPatient(parts.partPatient());
            feuille.ajouterLigne(ligne);

            totalTarif = totalTarif.add(cote.tarifReference());
            totalAssurance = totalAssurance.add(parts.partAssurance());
            totalPatient = totalPatient.add(parts.partPatient());
        }

        feuille.setTotalTarif(totalTarif.setScale(Remboursement.ECHELLE_MONTANT, java.math.RoundingMode.HALF_UP));
        feuille.setTotalAssurance(totalAssurance.setScale(Remboursement.ECHELLE_MONTANT, java.math.RoundingMode.HALF_UP));
        feuille.setTotalPatient(totalPatient.setScale(Remboursement.ECHELLE_MONTANT, java.math.RoundingMode.HALF_UP));
        feuilles.save(feuille);

        // Trace certifiee dans l'historique du patient
        EvenementHistorique evenement = new EvenementHistorique(idPatient, LocalDate.now(),
                EvenementHistorique.TypeEvenement.ACTE,
                "Feuille de soins emise (" + actes.size() + " acte(s), taux " + taux + "%)", idPraticien);
        evenement.setNumeroFeuille(feuille.getNumeroFeuille());
        historique.save(evenement);

        EmettreFeuilleDeSoinsResponse reponse = new EmettreFeuilleDeSoinsResponse();
        reponse.setFeuille(enFeuilleDeSoinsType(feuille));
        return reponse;
    }

    // ---- consulterHistorique : historique medical certifie, eventuellement filtre par periode ----

    @Transactional(readOnly = true)
    public ConsulterHistoriqueResponse consulterHistorique(String idPatient, LocalDate debut, LocalDate fin) {
        DossierPatient patient = patientOuErreur(idPatient);

        List<EvenementHistorique> evenements = (debut != null && fin != null)
                ? historique.findByIdPatientAndDateBetweenOrderByDateDesc(idPatient, debut, fin)
                : historique.findByIdPatientOrderByDateDesc(idPatient);

        ConsulterHistoriqueResponse reponse = new ConsulterHistoriqueResponse();
        reponse.setPatient(enPatientType(patient));
        for (EvenementHistorique evenement : evenements) {
            reponse.getEvenements().add(enEvenementHistoriqueType(evenement));
        }
        return reponse;
    }

    // ---- comparerPrisesEnCharge : comparaison des garanties de deux feuilles de soins ----

    @Transactional(readOnly = true)
    public ComparerPrisesEnChargeResponse comparerPrisesEnCharge(String numeroPremiere, String numeroSeconde) {
        FeuilleDeSoins premiere = feuilleOuErreur(numeroPremiere);
        FeuilleDeSoins seconde = feuilleOuErreur(numeroSeconde);

        ComparerPrisesEnChargeResponse reponse = new ComparerPrisesEnChargeResponse();
        comparerMontant(reponse, "totalTarif", premiere.getTotalTarif(), seconde.getTotalTarif());
        comparerMontant(reponse, "totalAssurance", premiere.getTotalAssurance(), seconde.getTotalAssurance());
        comparerMontant(reponse, "totalPatient", premiere.getTotalPatient(), seconde.getTotalPatient());
        comparerValeur(reponse, "statut", premiere.getStatut().name(), seconde.getStatut().name());

        boolean identiques = reponse.getDifferences().isEmpty();
        reponse.setIdentiques(identiques);
        return reponse;
    }

    private void comparerMontant(ComparerPrisesEnChargeResponse reponse, String critere,
                                 BigDecimal v1, BigDecimal v2) {
        if (v1.compareTo(v2) != 0) {
            ajouterDifference(reponse, critere, v1.toPlainString(), v2.toPlainString());
        }
    }

    private void comparerValeur(ComparerPrisesEnChargeResponse reponse, String critere, String v1, String v2) {
        if (!v1.equals(v2)) {
            ajouterDifference(reponse, critere, v1, v2);
        }
    }

    private void ajouterDifference(ComparerPrisesEnChargeResponse reponse, String critere,
                                  String valeurPremiere, String valeurSeconde) {
        DifferenceGarantieType difference = new DifferenceGarantieType();
        difference.setCritere(critere);
        difference.setValeurPremiere(valeurPremiere);
        difference.setValeurSeconde(valeurSeconde);
        reponse.getDifferences().add(difference);
    }

    // ---- Helpers communs ----

    private DossierPatient patientOuErreur(String idPatient) {
        return dossiers.findById(idPatient)
                .orElseThrow(() -> new ErreurMetierException(ErreurMetierException.PATIENT_INCONNU,
                        "Patient inconnu du systeme", "idPatient=" + idPatient));
    }

    private FeuilleDeSoins feuilleOuErreur(String numeroFeuille) {
        return feuilles.findById(numeroFeuille)
                .orElseThrow(() -> new ErreurMetierException(ErreurMetierException.FEUILLE_INTROUVABLE,
                        "Feuille de soins introuvable", "numeroFeuille=" + numeroFeuille));
    }

    private BigDecimal tauxPour(Couverture couverture) {
        return TAUX_PAR_REGIME.getOrDefault(couverture.getRegime(), TAUX_PAR_DEFAUT);
    }

    private String prochainNumeroFeuille() {
        return String.format("FS-%d-%04d", LocalDate.now().getYear(), feuilles.count() + 1);
    }

    // ---- Conversions vers les types JAXB du contrat ----

    private PatientType enPatientType(DossierPatient patient) {
        PatientType type = new PatientType();
        type.setIdentifiant(patient.getId());
        type.setNom(patient.getNom());
        type.setPrenom(patient.getPrenom());
        type.setDateNaissance(toXmlDate(patient.getDateNaissance()));
        return type;
    }

    private CouvertureType enCouvertureType(Couverture couverture) {
        CouvertureType type = new CouvertureType();
        type.setNumeroAffiliation(couverture.getNumeroAffiliation());
        type.setRegime(couverture.getRegime());
        type.setStatutDroits(StatutDroitsType.valueOf(couverture.getStatutDroits().name()));
        type.setDateDebutValidite(toXmlDate(couverture.getDateDebutValidite()));
        type.setDateFinValidite(toXmlDate(couverture.getDateFinValidite()));
        return type;
    }

    private FeuilleDeSoinsType enFeuilleDeSoinsType(FeuilleDeSoins feuille) {
        FeuilleDeSoinsType type = new FeuilleDeSoinsType();
        type.setNumeroFeuille(feuille.getNumeroFeuille());
        type.setDateEmission(toXmlDateTime(feuille.getDateEmission()));
        type.setIdPatient(feuille.getIdPatient());
        type.setIdPraticien(feuille.getIdPraticien());
        type.setTotalTarif(feuille.getTotalTarif());
        type.setTotalAssurance(feuille.getTotalAssurance());
        type.setTotalPatient(feuille.getTotalPatient());
        type.setStatut(healthCare.soap.model.StatutFeuilleType.valueOf(feuille.getStatut().name()));
        for (LigneActe ligne : feuille.getLignes()) {
            LigneActeType ligneType = new LigneActeType();
            ligneType.setCodeActe(ligne.getCodeActe());
            ligneType.setLibelle(ligne.getLibelle());
            ligneType.setTarifReference(ligne.getTarifReference());
            ligneType.setTauxRemboursement(ligne.getTauxRemboursement());
            ligneType.setPartAssurance(ligne.getPartAssurance());
            ligneType.setPartPatient(ligne.getPartPatient());
            type.getLignes().add(ligneType);
        }
        return type;
    }

    private EvenementHistoriqueType enEvenementHistoriqueType(EvenementHistorique evenement) {
        EvenementHistoriqueType type = new EvenementHistoriqueType();
        type.setDate(toXmlDate(evenement.getDate()));
        type.setType(TypeEvenementType.valueOf(evenement.getType().name()));
        type.setDescription(evenement.getDescription());
        type.setIdPraticien(evenement.getIdPraticien());
        type.setNumeroFeuille(evenement.getNumeroFeuille());
        return type;
    }

    private XMLGregorianCalendar toXmlDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(date.toString());
        } catch (Exception e) {
            throw new IllegalStateException("Date non convertible : " + date, e);
        }
    }

    private XMLGregorianCalendar toXmlDateTime(LocalDateTime dateHeure) {
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(dateHeure.toString());
        } catch (Exception e) {
            throw new IllegalStateException("Date non convertible : " + dateHeure, e);
        }
    }
}
