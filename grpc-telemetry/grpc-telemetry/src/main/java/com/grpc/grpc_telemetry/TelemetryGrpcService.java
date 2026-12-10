package com.grpc.grpc_telemetry;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.grpc.server.service.GrpcService;

import io.grpc.stub.StreamObserver;
import tn.smarthealth.telemetry.Alert;
import tn.smarthealth.telemetry.AlertSubscription;
import tn.smarthealth.telemetry.Severity;
import tn.smarthealth.telemetry.StreamSummary;
import tn.smarthealth.telemetry.TelemetryServiceGrpc;
import tn.smarthealth.telemetry.VitalSign;

/**
 * Service 4 — Télémétrie médicale & alertes urgence temps réel
 *
 * - StreamVitals : le capteur IoT envoie un flux de mesures (client streaming)
 *   Chaque mesure est évaluée contre les seuils cliniques; si un seuil est
 *   dépassé, une Alerte est créée et publiée sur l'AlertBus
 * - SubscribeAlerts : le consommateur (orchestrator) reçoit les alertes en
 *   direct (server streaming), filtrées par niveau de gravité minimum
 */
@GrpcService
public class TelemetryGrpcService extends TelemetryServiceGrpc.TelemetryServiceImplBase {

	// execute la tache appelante (petit callback de désinscription)
	private static final java.util.concurrent.Executor RUN_DIRECT = Runnable::run;

	private final AlertBus alertBus;
	private final ThresholdRules rules;

	public TelemetryGrpcService(AlertBus alertBus, ThresholdRules rules) {
		this.alertBus = alertBus;
		this.rules = rules;
	}

	@Override
	public StreamObserver<VitalSign> streamVitals(StreamObserver<StreamSummary> responseObserver) {
		AtomicInteger received = new AtomicInteger();
		AtomicInteger alertsRaised = new AtomicInteger();

		return new StreamObserver<>() {
			@Override
			public void onNext(VitalSign vital) {
				received.incrementAndGet();
				for (Alert alert : rules.evaluate(vital)) {
					alertsRaised.incrementAndGet();
					alertBus.publish(alert);
				}
			}

			@Override
			public void onError(Throwable t) {
				// flux interrompu brutalement par le capteur: rien a finaliser
			}

			@Override
			public void onCompleted() {
				responseObserver.onNext(StreamSummary.newBuilder()
						.setReceived(received.get())
						.setAlertsRaised(alertsRaised.get())
						.build());
				responseObserver.onCompleted();
			}
		};
	}

	@Override
	public void subscribeAlerts(AlertSubscription request, StreamObserver<Alert> responseObserver) {
		Severity minSeverity = request.getMinSeverity();
		// WARNING = toutes les alertes ; CRITICAL = seulement les critiques
		if (minSeverity == Severity.SEVERITY_UNSPECIFIED) {
			minSeverity = Severity.WARNING;
		}
		alertBus.subscribe(responseObserver, minSeverity);
		// le flux reste ouvert: les alertes arrivent au fil de l'eau
		// si le client annule, on désinscrit l'abonné
		io.grpc.Context.current().addListener(
				ctx -> alertBus.unsubscribe(responseObserver),
				RUN_DIRECT);
	}
}
