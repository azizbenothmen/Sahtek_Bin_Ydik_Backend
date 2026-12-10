package com.orchestrator.orchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "orchestrator")
public class OrchestratorProperties {

    private long dedupWindowSeconds = 60;
    private Services services = new Services();

    public long getDedupWindowSeconds() {
        return dedupWindowSeconds;
    }

    public void setDedupWindowSeconds(long dedupWindowSeconds) {
        this.dedupWindowSeconds = dedupWindowSeconds;
    }

    public Services getServices() {
        return services;
    }

    public void setServices(Services services) {
        this.services = services;
    }

    public static class Services {
        private Telemetry telemetry = new Telemetry();
        private Soap soap = new Soap();
        private Rest rest = new Rest();
        private Graphql graphql = new Graphql();
        private Gateway gateway = new Gateway();

        public Telemetry getTelemetry() {
            return telemetry;
        }

        public void setTelemetry(Telemetry telemetry) {
            this.telemetry = telemetry;
        }

        public Soap getSoap() {
            return soap;
        }

        public void setSoap(Soap soap) {
            this.soap = soap;
        }

        public Rest getRest() {
            return rest;
        }

        public void setRest(Rest rest) {
            this.rest = rest;
        }

        public Graphql getGraphql() {
            return graphql;
        }

        public void setGraphql(Graphql graphql) {
            this.graphql = graphql;
        }

        public Gateway getGateway() {
            return gateway;
        }

        public void setGateway(Gateway gateway) {
            this.gateway = gateway;
        }
    }

    public static class Telemetry {
        private String host = "localhost";
        private int port = 8005;
        private boolean autoSubscribe = true;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public boolean isAutoSubscribe() {
            return autoSubscribe;
        }

        public void setAutoSubscribe(boolean autoSubscribe) {
            this.autoSubscribe = autoSubscribe;
        }
    }

    public static class Soap {
        private String url = "http://localhost:8083/ws/dossier-patient";
        private String token = "JETON-CNAS-DEMO-2026";
        private String callerId = "orchestrator";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getCallerId() {
            return callerId;
        }

        public void setCallerId(String callerId) {
            this.callerId = callerId;
        }
    }

    public static class Rest {
        private String url = "http://localhost:8002";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class Graphql {
        private String url = "http://localhost:8004/graphql";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public static class Gateway {
        private String host = "localhost";
        private int port = 9090;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }
    }
}
