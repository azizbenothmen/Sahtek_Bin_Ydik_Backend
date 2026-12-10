package com.grpc.grpc_telemetry;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.grpc.stub.StreamObserver;
import tn.smarthealth.telemetry.Alert;
import tn.smarthealth.telemetry.Severity;

// hub d'alertes en mémoire: les consommateurs (ex: l'orchestrator) s'y abonnent via SubscribeAlerts le flux StreamVitals y publie (pas de bd)

@Component
public class AlertBus {

	private static final Logger log = LoggerFactory.getLogger(AlertBus.class);

	private record Subscriber(StreamObserver<Alert> observer, Severity minSeverity) {}

	private final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();

	public void subscribe(StreamObserver<Alert> observer, Severity minSeverity) {
		subscribers.add(new Subscriber(observer, minSeverity));
		log.info("Nouvel abonné aux alertes (min_severity={})", minSeverity);
	}

	public void unsubscribe(StreamObserver<Alert> observer) {
		subscribers.removeIf(s -> s.observer() == observer);
	}

	// diffuse l'alerte a tous les abonnes dont le niveau minimum est atteint 
	public void publish(Alert alert) {
		log.warn("ALERTE {} [{}] patient={}", alert.getType(), alert.getSeverity(), alert.getPatientId());
		for (Subscriber sub : subscribers) {
			if (alert.getSeverityValue() >= sub.minSeverity().getNumber()) {
				try {
					sub.observer().onNext(alert);
				} catch (Exception e) {
					// (client deconnecté) on le retire
					unsubscribe(sub.observer());
				}
			}
		}
	}
}
