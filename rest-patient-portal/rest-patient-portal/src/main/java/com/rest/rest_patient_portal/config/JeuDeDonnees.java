package com.rest.rest_patient_portal.config;

import com.rest.rest_patient_portal.model.Creneau;
import com.rest.rest_patient_portal.model.MedicamentEmbeddable;
import com.rest.rest_patient_portal.model.Patient;
import com.rest.rest_patient_portal.model.Prescription;
import com.rest.rest_patient_portal.model.Praticien;
import com.rest.rest_patient_portal.model.RendezVous;
import com.rest.rest_patient_portal.model.StatutCreneau;
import com.rest.rest_patient_portal.model.StatutRendezVous;
import com.rest.rest_patient_portal.repository.CreneauRepository;
import com.rest.rest_patient_portal.repository.PatientRepository;
import com.rest.rest_patient_portal.repository.PrescriptionRepository;
import com.rest.rest_patient_portal.repository.PraticienRepository;
import com.rest.rest_patient_portal.repository.RendezVousRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Jeu de donnees de demonstration, insere au demarrage si la base est vide.
// Patients alignes sur le dataset commun de la plateforme (meme identites que soap-patient-record
// et graphql-dashboard : P-0001 Amira Ben Salah, P-0002 Karim Trabelsi, ...).
@Configuration
public class JeuDeDonnees {

    private static final Logger log = LoggerFactory.getLogger(JeuDeDonnees.class);

    @Bean
    public CommandLineRunner initialiserDonnees(PatientRepository patients, PraticienRepository praticiens,
                                                 CreneauRepository creneaux, RendezVousRepository rendezVous,
                                                 PrescriptionRepository prescriptions) {
        return args -> {
            if (patients.count() > 0) {
                return;
            }

            // ---- Patients (identites du dataset commun de la plateforme) ----
            patients.saveAll(List.of(
                    new Patient("P-0001", "Ben Salah", "Amira", LocalDate.of(1959, 3, 12),
                            "+21620123456", "amira.bensalah@example.tn", "12 rue de la Liberte, Tunis"),
                    new Patient("P-0002", "Trabelsi", "Karim", LocalDate.of(1972, 5, 2),
                            "+21620987654", "karim.trabelsi@example.tn", "5 avenue Habib Bourguiba, Sousse"),
                    new Patient("P-0003", "Gharbi", "Nesrine", LocalDate.of(1984, 9, 21),
                            "+21622445566", "nesrine.gharbi@example.tn", "8 rue de la Republique, Ariana"),
                    new Patient("P-0004", "Mansour", "Youssef", LocalDate.of(1955, 11, 30),
                            "+21698112233", "youssef.mansour@example.tn", "3 impasse des Oliviers, Nabeul")
            ));

            // ---- Praticiens ----
            praticiens.saveAll(List.of(
                    new Praticien("DR-001", "Ben Ali", "Sami", "Cardiologie", "Cardiologie"),
                    new Praticien("DR-002", "Kacem", "Nadia", "Pneumologie", "Pneumologie"),
                    new Praticien("DR-003", "Haddad", "Youssef", "Endocrinologie", "Endocrinologie")
            ));

            // ---- Creneaux : aujourd'hui + 1 a 3 jours, 30 minutes chacun ----
            OffsetDateTime base = OffsetDateTime.now(ZoneOffset.UTC).plusDays(1).withHour(9).withMinute(0);
            List<Creneau> creneauxLibres = List.of(
                    new Creneau("DR-001", "Cardiologie", base, base.plusMinutes(30), StatutCreneau.LIBRE),
                    new Creneau("DR-001", "Cardiologie", base.plusHours(1), base.plusHours(1).plusMinutes(30), StatutCreneau.LIBRE),
                    new Creneau("DR-001", "Cardiologie", base.plusDays(2), base.plusDays(2).plusMinutes(30), StatutCreneau.LIBRE),
                    new Creneau("DR-002", "Pneumologie", base.plusHours(3), base.plusHours(3).plusMinutes(30), StatutCreneau.LIBRE),
                    new Creneau("DR-002", "Pneumologie", base.plusDays(1), base.plusDays(1).plusMinutes(30), StatutCreneau.LIBRE),
                    new Creneau("DR-003", "Endocrinologie", base.plusHours(2), base.plusHours(2).plusMinutes(30), StatutCreneau.LIBRE)
            );
            creneaux.saveAll(creneauxLibres);

            // ---- Rendez-vous existant : controle mensuel d'Amira chez le cardiologue ----
            Creneau premierCreneau = creneauxLibres.get(0);
            premierCreneau.setStatut(StatutCreneau.OCCUPE);
            creneaux.save(premierCreneau);
            rendezVous.save(new RendezVous("P-0001", premierCreneau.getId(), "DR-001",
                    premierCreneau.getDebut(), premierCreneau.getFin(),
                    "Controle mensuel insuffisance cardiaque", StatutRendezVous.CONFIRME, false));

            // ---- Prescriptions ----
            prescriptions.saveAll(List.of(
                    new Prescription("P-0001", "DR-001", LocalDate.now().minusDays(30),
                            List.of(
                                    new MedicamentEmbeddable("Ramipril", "5 mg - 1 comprime matin", 30),
                                    new MedicamentEmbeddable("Furosemide", "40 mg - 1 comprime midi", 30)
                            ),
                            List.of("Bilan lipidique", "ECG")),
                    new Prescription("P-0002", "DR-002", LocalDate.now().minusDays(15),
                            List.of(new MedicamentEmbeddable("Salbutamol", "2 bouffees - si besoin", null)),
                            List.of("Spirometrie"))
            ));

            log.info("Jeu de donnees initialise : 4 patients, 3 praticiens, 6 creneaux, 1 rendez-vous, 2 prescriptions");
        };
    }
}
