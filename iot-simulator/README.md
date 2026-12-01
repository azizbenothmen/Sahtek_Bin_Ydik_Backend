# Capteur IoT virtuel (simulateur Python)

Script de test du service gRPC `grpc-telemetry`. Aucun capteur réel : on
simule un patient à domicile avec un capteur cardiaque qui envoie un flux
de mesures et traverse une crise (tachycardie + hypoxie + hyperthermie).

## Installation (une fois)

```bash
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
```

## Régénérer les stubs (si telemetry.proto change)

Les stubs sont générés depuis **le seul fichier `.proto` partagé** :

```bash
.venv/bin/python -m grpc_tools.protoc \
  -I../grpc-telemetry/grpc-telemetry/src/main/proto \
  --python_out=stubs --grpc_python_out=stubs \
  ../grpc-telemetry/grpc-telemetry/src/main/proto/telemetry.proto
```

## Lancer

1. Démarrer le service gRPC : `cd ../grpc-telemetry/grpc-telemetry && ./mvnw spring-boot:run`
2. Lancer le capteur :

```bash
.venv/bin/python capteur.py          # ou : .venv/bin/python capteur.py P-0002
```

Le script affiche les mesures envoyées, les alertes reçues en direct,
puis le récapitulatif renvoyé par le serveur.
