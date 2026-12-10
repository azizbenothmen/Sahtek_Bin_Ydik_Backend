#!/usr/bin/env python3
"""
Capteur IoT virtuel — patient connecté à domicile.

Simule un capteur cardiaque qui envoie un flux de mesures biométriques
vers le service gRPC de télémétrie (StreamVitals), et écoute les alertes
émises en temps réel (SubscribeAlerts).

Prérequis : le service grpc-telemetry doit tourner sur localhost:8005
(port configurable via la variable d'environnement TELEMETRY_GRPC_PORT).

Usage :
    python3 capteur.py            # patient P-0001 par défaut
    python3 capteur.py P-0002
"""

import os
import sys
import time
import threading
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent / "stubs"))

import grpc
import telemetry_pb2 as pb
import telemetry_pb2_grpc as pb_grpc

SERVER = "localhost:" + os.environ.get("TELEMETRY_GRPC_PORT", "8005")
PATIENT_ID = sys.argv[1] if len(sys.argv) > 1 else "P-0001"


def ecouter_alertes(stop: threading.Event):
    """Souscripteur : affiche les alertes reçues en direct (server streaming)."""
    with grpc.insecure_channel(SERVER) as channel:
        stub = pb_grpc.TelemetryServiceStub(channel)
        sub = pb.AlertSubscription(min_severity=pb.WARNING)  # WARNING = tout recevoir
        try:
            for alert in stub.SubscribeAlerts(sub):
                if stop.is_set():
                    break
                if alert.patient_id != PATIENT_ID:
                    continue
                print(f"  \033[91m[ALERTE {alert.severity}]\033[0m "
                      f"{alert.type} — {alert.message} ({alert.timestamp})")
        except grpc.RpcError:
            pass  # flux fermé à l'arrêt du script


def envoyer_mesures(stub):
    """Producteur : un flux de mesures normales puis une crise, puis retour au calme."""
    normal = [
        (72, 98, 37.0), (75, 98, 37.1), (78, 97, 37.0),
        (80, 97, 37.2), (76, 98, 37.0), (82, 96, 37.1),
    ]
    crise = [
        (110, 94, 37.8),   # WARNING : tachycardie + désaturation + fièvre
        (152, 86, 39.8),   # CRITICAL : TACHYCARDIE + HYPOXIE + HYPERTHERMIE
        (161, 82, 40.1),   # CRITICAL : ça continue
    ]
    retour = [(95, 95, 38.2), (78, 98, 37.1), (74, 98, 37.0)]

    def series():
        for hr, spo2, temp in normal + crise + retour:
            mesure = pb.VitalSign(
                patient_id=PATIENT_ID,
                heart_rate=hr,
                spo2=spo2,
                temperature=temp,
                timestamp=datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
            )
            print(f"  mesure envoyée : pouls={hr:3d}  SpO2={spo2:3d}%  T={temp}°C")
            yield mesure
            time.sleep(0.8)

    summary = stub.StreamVitals(series())
    print(f"\nRécapitulatif du serveur : {summary.received} mesures reçues, "
          f"{summary.alerts_raised} alertes déclenchées.")


def main():
    stop = threading.Event()
    listener = threading.Thread(target=ecouter_alertes, args=(stop,), daemon=True)
    listener.start()
    time.sleep(0.5)  # laisser le souscripteur s'abonner avant d'envoyer les mesures

    print(f"Capteur virtuel du patient {PATIENT_ID} -> {SERVER}")
    print("--- mesures normales ---")
    with grpc.insecure_channel(SERVER) as channel:
        envoyer_mesures(pb_grpc.TelemetryServiceStub(channel))

    stop.set()
    print("Capteur déconnecté. Au revoir.")


if __name__ == "__main__":
    main()
