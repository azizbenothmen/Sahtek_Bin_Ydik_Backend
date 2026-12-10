package com.api_gateway.api_gateway.grpc;

import com.api_gateway.api_gateway.dto.BroadcastAckDto;
import com.api_gateway.api_gateway.dto.IncidentNotificationDto;
import com.api_gateway.api_gateway.realtime.SseNotificationHub;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
import tn.smarthealth.gateway.grpc.BroadcastAck;
import tn.smarthealth.gateway.grpc.GatewayNotificationServiceGrpc;
import tn.smarthealth.gateway.grpc.IncidentReportNotification;

@GrpcService
public class GatewayNotificationGrpcService
        extends GatewayNotificationServiceGrpc.GatewayNotificationServiceImplBase {

    private final SseNotificationHub sseHub;

    public GatewayNotificationGrpcService(SseNotificationHub sseHub) {
        this.sseHub = sseHub;
    }

    @Override
    public void publishIncidentReport(
            IncidentReportNotification request,
            StreamObserver<BroadcastAck> responseObserver
    ) {
        BroadcastAckDto ack = sseHub.broadcast(toDto(request));
        responseObserver.onNext(BroadcastAck.newBuilder()
                .setDelivered(ack.delivered())
                .setActiveClients(ack.activeClients())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<IncidentReportNotification> streamIncidentReports(
            StreamObserver<BroadcastAck> responseObserver
    ) {
        return new StreamObserver<>() {
            private int count = 0;

            @Override
            public void onNext(IncidentReportNotification value) {
                sseHub.broadcast(toDto(value));
                count++;
            }

            @Override
            public void onError(Throwable t) {
            }

            @Override
            public void onCompleted() {
                responseObserver.onNext(BroadcastAck.newBuilder()
                        .setDelivered(count > 0)
                        .setActiveClients(sseHub.getActiveClientCount())
                        .build());
                responseObserver.onCompleted();
            }
        };
    }

    private IncidentNotificationDto toDto(IncidentReportNotification request) {
        return new IncidentNotificationDto(
                request.getIncidentId(),
                request.getPatientId(),
                request.getAlertId(),
                request.getAlertType(),
                request.getSeverity().name(),
                request.getStatus(),
                request.getStep(),
                request.getAssuranceValide(),
                request.getTauxRemboursement(),
                request.getInterventionId(),
                request.getRendezVousUrgence(),
                request.getMessage(),
                request.getTimestamp()
        );
    }
}
