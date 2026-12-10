package com.orchestrator.orchestrator.grpc;

import com.orchestrator.orchestrator.config.OrchestratorProperties;
import com.orchestrator.orchestrator.services.orchestratorService;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.smarthealth.telemetry.Alert;
import tn.smarthealth.telemetry.AlertSubscription;
import tn.smarthealth.telemetry.Severity;
import tn.smarthealth.telemetry.TelemetryServiceGrpc;

@Component
public class TelemetryAlertSubscriber {

    private static final Logger log = LoggerFactory.getLogger(TelemetryAlertSubscriber.class);

    private final OrchestratorProperties properties;
    private final orchestratorService orchestratorService;
    private final ScheduledExecutorService reconnectExecutor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "telemetry-grpc-subscriber");
                t.setDaemon(true);
                return t;
            });
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile ManagedChannel channel;

    public TelemetryAlertSubscriber(
            OrchestratorProperties properties,
            orchestratorService orchestratorService
    ) {
        this.properties = properties;
        this.orchestratorService = orchestratorService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        if (!properties.getServices().getTelemetry().isAutoSubscribe()) {
            log.info("Souscription automatique gRPC telemetry desactivee");
            return;
        }
        if (running.compareAndSet(false, true)) {
            subscribe();
        }
    }

    private void subscribe() {
        if (!running.get()) {
            return;
        }
        OrchestratorProperties.Telemetry cfg = properties.getServices().getTelemetry();
        log.info("Connexion au flux d'alertes gRPC telemetry {}:{}", cfg.getHost(), cfg.getPort());

        closeChannel();
        channel = ManagedChannelBuilder.forAddress(cfg.getHost(), cfg.getPort())
                .usePlaintext()
                .build();

        TelemetryServiceGrpc.TelemetryServiceStub stub = TelemetryServiceGrpc.newStub(channel);
        AlertSubscription subscription = AlertSubscription.newBuilder()
                .setMinSeverity(Severity.WARNING)
                .build();

        stub.subscribeAlerts(subscription, new StreamObserver<>() {
            @Override
            public void onNext(Alert alert) {
                log.info("Alerte gRPC recue: id={}, patient={}, severity={}, type={}",
                        alert.getAlertId(), alert.getPatientId(), alert.getSeverity(), alert.getType());
                try {
                    orchestratorService.handleTelemetryAlert(alert);
                } catch (Exception ex) {
                    log.error("Erreur traitement alerte {}: {}", alert.getAlertId(), ex.getMessage(), ex);
                }
            }

            @Override
            public void onError(Throwable t) {
                log.warn("Flux gRPC telemetry interrompu ({}), nouvelle tentative dans 5s", t.getMessage());
                scheduleReconnect();
            }

            @Override
            public void onCompleted() {
                log.info("Flux gRPC telemetry ferme par le serveur, nouvelle tentative dans 5s");
                scheduleReconnect();
            }
        });
    }

    private void scheduleReconnect() {
        if (running.get() && !reconnectExecutor.isShutdown()) {
            reconnectExecutor.schedule(this::subscribe, 5, TimeUnit.SECONDS);
        }
    }

    private synchronized void closeChannel() {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdownNow();
        }
    }

    @PreDestroy
    public void shutdown() {
        running.set(false);
        reconnectExecutor.shutdownNow();
        closeChannel();
    }
}
