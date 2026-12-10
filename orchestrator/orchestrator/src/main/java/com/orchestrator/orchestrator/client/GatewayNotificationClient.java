package com.orchestrator.orchestrator.client;

import com.orchestrator.orchestrator.config.OrchestratorProperties;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;
import tn.smarthealth.gateway.grpc.BroadcastAck;
import tn.smarthealth.gateway.grpc.GatewayNotificationServiceGrpc;
import tn.smarthealth.gateway.grpc.IncidentReportNotification;

@Component
public class GatewayNotificationClient {

    private final OrchestratorProperties properties;
    private ManagedChannel channel;

    public GatewayNotificationClient(OrchestratorProperties properties) {
        this.properties = properties;
    }

    public BroadcastAck publishReport(IncidentReportNotification notification) {
        ManagedChannel ch = getOrCreateChannel();
        GatewayNotificationServiceGrpc.GatewayNotificationServiceBlockingStub stub =
                GatewayNotificationServiceGrpc.newBlockingStub(ch)
                        .withDeadlineAfter(5, TimeUnit.SECONDS);
        return stub.publishIncidentReport(notification);
    }

    private synchronized ManagedChannel getOrCreateChannel() {
        if (channel == null || channel.isShutdown() || channel.isTerminated()) {
            OrchestratorProperties.Gateway gw = properties.getServices().getGateway();
            channel = ManagedChannelBuilder.forAddress(gw.getHost(), gw.getPort())
                    .usePlaintext()
                    .build();
        }
        return channel;
    }

    @PreDestroy
    public synchronized void shutdown() {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdownNow();
        }
    }
}
