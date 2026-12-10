package com.api_gateway.api_gateway.dto;

public record BroadcastAckDto(
        boolean delivered,
        int activeClients
) {
}
