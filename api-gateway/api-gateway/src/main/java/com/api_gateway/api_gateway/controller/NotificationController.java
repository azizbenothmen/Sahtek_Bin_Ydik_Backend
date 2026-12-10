package com.api_gateway.api_gateway.controller;

import com.api_gateway.api_gateway.dto.BroadcastAckDto;
import com.api_gateway.api_gateway.dto.IncidentNotificationDto;
import com.api_gateway.api_gateway.realtime.SseNotificationHub;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1")
public class NotificationController {

    private final SseNotificationHub sseHub;

    @Value("${gateway.services.rest-portal-url}")
    private String restPortalUrl;

    @Value("${gateway.services.graphql-dashboard-url}")
    private String graphqlDashboardUrl;

    @Value("${gateway.services.orchestrator-url}")
    private String orchestratorUrl;

    public NotificationController(SseNotificationHub sseHub) {
        this.sseHub = sseHub;
    }

    @GetMapping(path = "/notifications/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications(@RequestParam(required = false) String patientId) {
        return sseHub.subscribe(patientId);
    }

    @PostMapping("/notifications/broadcast")
    public ResponseEntity<BroadcastAckDto> broadcastNotification(@RequestBody IncidentNotificationDto notification) {
        return ResponseEntity.ok(sseHub.broadcast(notification));
    }

    @GetMapping("/notifications/recent")
    public List<IncidentNotificationDto> recentNotifications(@RequestParam(required = false) String patientId) {
        return sseHub.getRecent(patientId);
    }

    @GetMapping("/gateway/routes")
    public Map<String, Object> gatewayRoutesInfo() {
        return Map.of(
                "service", "api-gateway",
                "activeSseClients", sseHub.getActiveClientCount(),
                "routes", Map.of(
                        "rest-patient-portal", Map.of(
                                "target", restPortalUrl,
                                "paths", List.of("/api/v1/praticiens/**", "/api/v1/creneaux/**", "/api/v1/rendez-vous/**", "/api/v1/patients/**", "/api/v1/interventions-urgence/**", "/rest/**")
                        ),
                        "graphql-dashboard", Map.of(
                                "target", graphqlDashboardUrl,
                                "paths", List.of("/graphql/**", "/graphiql/**", "/dashboard/**")
                        ),
                        "orchestrator", Map.of(
                                "target", orchestratorUrl,
                                "paths", List.of("/api/v1/incidents/**", "/api/v1/workflows/**", "/orchestrator/**")
                        )
                )
        );
    }
}
