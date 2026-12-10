package com.api_gateway.api_gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayRoutesConfig {

    @Value("${gateway.services.rest-portal-url}")
    private String restPortalUrl;

    @Value("${gateway.services.graphql-dashboard-url}")
    private String graphqlDashboardUrl;

    @Value("${gateway.services.orchestrator-url}")
    private String orchestratorUrl;

    @Value("${gateway.services.soap-patient-url}")
    private String soapPatientUrl;

    @Bean
    public RouterFunction<ServerResponse> restPortalRoutes() {
        return GatewayRouterFunctions.route("rest-patient-portal-direct")
                .route(GatewayRequestPredicates.path(
                                "/api/v1/praticiens",
                                "/api/v1/praticiens/**",
                                "/api/v1/creneaux",
                                "/api/v1/creneaux/**",
                                "/api/v1/rendez-vous",
                                "/api/v1/rendez-vous/**",
                                "/api/v1/patients/**",
                                "/api/v1/prescriptions",
                                "/api/v1/interventions-urgence",
                                "/api/v1/interventions-urgence/**"
                        ),
                        HandlerFunctions.http())
                .filter(FilterFunctions.uri(restPortalUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> restPortalPrefixedRoutes() {
        return GatewayRouterFunctions.route("rest-patient-portal-prefixed")
                .route(GatewayRequestPredicates.path("/rest/**"), HandlerFunctions.http())
                .filter(FilterFunctions.stripPrefix(1))
                .filter(FilterFunctions.uri(restPortalUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> graphqlDashboardRoutes() {
        return GatewayRouterFunctions.route("graphql-dashboard-direct")
                .route(GatewayRequestPredicates.path("/graphql", "/graphql/**", "/graphiql", "/graphiql/**"),
                        HandlerFunctions.http())
                .filter(FilterFunctions.uri(graphqlDashboardUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> graphqlDashboardPrefixedRoutes() {
        return GatewayRouterFunctions.route("graphql-dashboard-prefixed")
                .route(GatewayRequestPredicates.path("/dashboard/**"), HandlerFunctions.http())
                .filter(FilterFunctions.stripPrefix(1))
                .filter(FilterFunctions.uri(graphqlDashboardUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orchestratorRoutes() {
        return GatewayRouterFunctions.route("orchestrator-direct")
                .route(GatewayRequestPredicates.path(
                                "/api/v1/incidents",
                                "/api/v1/incidents/**",
                                "/api/v1/workflows",
                                "/api/v1/workflows/**"
                        ),
                        HandlerFunctions.http())
                .filter(FilterFunctions.uri(orchestratorUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orchestratorPrefixedRoutes() {
        return GatewayRouterFunctions.route("orchestrator-prefixed")
                .route(GatewayRequestPredicates.path("/orchestrator/**"), HandlerFunctions.http())
                .filter(FilterFunctions.stripPrefix(1))
                .filter(FilterFunctions.uri(orchestratorUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> soapPatientRecordRoutes() {
        // Service SOAP patient : WSDL + endpoint Spring WS (/ws/**) — tout derriere la Gateway :8080
        return GatewayRouterFunctions.route("soap-patient-record")
                .route(GatewayRequestPredicates.path("/ws/**", "/ws"), HandlerFunctions.http())
                .filter(FilterFunctions.uri(soapPatientUrl))
                .build();
    }
}
