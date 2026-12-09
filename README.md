# SmartHealth — Plateforme Microservices e-Santé (SOC)

> ⚠️ *Projet en cours de développement — ce README sera complété à la fin du projet.*

## Description

Ce projet est une plateforme **e-Santé (SmartHealth)** basée sur une architecture microservices et orientée services (**SOC**), combinant plusieurs protocoles de communication (**REST**, **SOAP**, **gRPC**, **GraphQL** et **SSE / WebSocket**) autour d'un **API Gateway** et d'un **Orchestrateur** d'incidents médicaux.

Elle permet de gérer le portail patient, les dossiers médicaux et droits d'assurance, la télémétrie IoT en temps réel, la consolidation de données pour le tableau de bord médecin, ainsi que le déclenchement automatisé d'interventions d'urgence.

---

## Architecture

![Architecture du projet](./Architecture.jpeg)

---

## Flux (Flow) de la plateforme

1. **Flux Client classique (Portail & Tableau de bord)** :
   - Le **Client** envoie ses requêtes via l'**API Gateway**, qui route vers :
     - **`rest-patient-portal`** (HTTP / REST) pour la gestion des praticiens, créneaux, rendez-vous, profils patients et prescriptions.
     - **`graphql-dashboard`** (GraphQL) pour consulter les données agrégées des patients (constantes, alertes, traitements, fiches d'intervention).

2. **Flux Télémétrie & Orchestration d'urgence** :
   - Un **`iot-simulator`** envoie un flux continu de constantes vitales (`VitalSign` : fréquence cardiaque, SpO₂, température) vers **`grpc-telemetry`** via **gRPC** (*client streaming* `StreamVitals`).
   - En cas de dépassement de seuil (`WARNING` / `CRITICAL`), **`grpc-telemetry`** diffuse les alertes en temps réel vers l'**`orchestrator`** (*server streaming* `SubscribeAlerts`).
   - L'**`orchestrator`** pilote alors le workflow de prise en charge :
     1. **Réception de l'alerte** (`ALERT_RECEIVED`) et déduplication de l'incident.
     2. **Vérification du dossier patient & couverture d'assurance** via **`soap-patient-record`** (SOAP / XML).
     3. **Déclenchement de l'intervention d'urgence / prise de rendez-vous** via **`rest-patient-portal`** (REST).
     4. **Consolidation de la fiche d'intervention** dans **`graphql-dashboard`** (GraphQL).
     5. **Diffusion du rapport en temps réel** vers le **Client** via l'**API Gateway** (SSE / WebSocket).

---

## Services & Informations techniques

| Service | Rôle | Protocole(s) | Port | Base de données |
| :--- | :--- | :--- | :--- | :--- |
| `api-gateway` | Point d'entrée unique, routage et temps réel | HTTP, SSE / WebSocket | Défaut (`8080`) | — |
| `rest-patient-portal` | Portail patient, RDV, créneaux, urgences | REST (OpenAPI 3) | `8002` | H2 |
| `soap-patient-record` | Dossier patient & vérification droits/assurance | SOAP / XML (XSD) | `8003` (`8083` dans `application.properties`) | H2 |
| `graphql-dashboard` | Tableau de bord & fiches d'intervention consolidées | GraphQL | `8004` | H2 |
| `grpc-telemetry` | Ingestion des constantes IoT et détection d'alertes | gRPC (Protobuf) | `8005` | — |
| `orchestrator` | Orchestration des incidents et workflow d'urgence | gRPC, SOAP, REST, GraphQL | `8006` | H2 |

### Stack technique
- **Langage** : Java 25
- **Framework** : Spring Boot 4.1.3 / Spring Cloud Gateway
- **Build** : Maven (`mvnw`)
- **Bases de données** : H2 (en mémoire)
- **Conteneurisation** : `compose.yaml` *(à compléter)*
