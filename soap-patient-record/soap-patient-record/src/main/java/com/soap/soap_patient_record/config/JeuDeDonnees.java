package com.soap.soap_patient_record.config;

import com.soap.soap_patient_record.model.Couverture;
import com.soap.soap_patient_record.model.DossierPatient;
import com.soap.soap_patient_record.model.EvenementHistorique;
import com.soap.soap_patient_record.repository.DossierPatientRepository;
import com.soap.soap_patient_record.repository.EvenementHistoriqueRepository;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Jeu de donnees de demonstration, insere au demarrage si la base est vide.
// Patients alignes sur le dataset commun de la plateforme (meme identites que graphql-dashboard).
@Configuration
public class JeuDeDonnees {

    private static final Logger log = LoggerFactory.getLogger(JeuDeDonnees.class);

    @Bean
    public CommandLineRunner initialiserDonnees(DossierPatientRepository dossiers,
                                                EvenementHistoriqueRepository historique) {
        return args -> {
            if (dossiers.count() > 0) {
                return;
            }

            // P-0001 : Amira Ben Salah - regime general, droits ACTIFS (taux 80%)
            DossierPatient amira = new DossierPatient("P-0001", "Ben Salah", "Amira", LocalDate.of(1959, 3, 12));
            new Couverture(amira, "123456789012", "Regime general", Couverture.StatutDroits.ACTIF,
                    LocalDate.of(2026, 1, 1), LocalDate.of(2027, 12, 31));

            // P-0002 : Karim Trabelsi - affection longue duree (taux 100%)
            DossierPatient karim = new DossierPatient("P-0002", "Trabelsi", "Karim", LocalDate.of(1972, 5, 2));
            new Couverture(karim, "234567890123", "Affection longue duree", Couverture.StatutDroits.ACTIF,
                    LocalDate.of(2026, 1, 1), null);

            // P-0003 : Nesrine Gharbi - regime reduit (taux 50%)
            DossierPatient nesrine = new DossierPatient("P-0003", "Gharbi", "Nesrine", LocalDate.of(1984, 9, 21));
            new Couverture(nesrine, "345678901234", "Regime reduit", Couverture.StatutDroits.ACTIF,
                    LocalDate.of(2026, 1, 1), LocalDate.of(2027, 6, 30));

            // P-0004 : Youssef Mansour - droits EXPIRES (demonstration du motif de refus)
            DossierPatient youssef = new DossierPatient("P-0004", "Mansour", "Youssef", LocalDate.of(1955, 11, 30));
            new Couverture(youssef, "456789012345", "Regime general", Couverture.StatutDroits.EXPIRE,
                    LocalDate.of(2025, 1, 1), LocalDate.of(2026, 6, 30));

            dossiers.saveAll(java.util.List.of(amira, karim, nesrine, youssef));

            // Historique medical certifie
            historique.saveAll(java.util.List.of(
                    new EvenementHistorique("P-0001", LocalDate.of(2026, 10, 15),
                            EvenementHistorique.TypeEvenement.CONSULTATION,
                            "Consultation cardiologique de controle - insuffisance cardiaque stable", "DR-001"),
                    new EvenementHistorique("P-0001", LocalDate.of(2026, 8, 2),
                            EvenementHistorique.TypeEvenement.HOSPITALISATION,
                            "Hospitalisation de 3 jours pour crise hypertensive", "DR-001"),
                    new EvenementHistorique("P-0002", LocalDate.of(2026, 11, 2),
                            EvenementHistorique.TypeEvenement.CONSULTATION,
                            "Consultation pneumologique - BPCO stade II", "DR-002"),
                    new EvenementHistorique("P-0003", LocalDate.of(2026, 9, 10),
                            EvenementHistorique.TypeEvenement.CONSULTATION,
                            "Consultation cardiologique - HTA essentielle", "DR-001"),
                    new EvenementHistorique("P-0004", LocalDate.of(2026, 5, 5),
                            EvenementHistorique.TypeEvenement.HOSPITALISATION,
                            "Hospitalisation neurologique - crise epileptique", "DR-003")
            ));

            log.info("Jeu de donnees initialise : 4 patients (P-0001..P-0004) avec couvertures CNAM et historique");
        };
    }
}
