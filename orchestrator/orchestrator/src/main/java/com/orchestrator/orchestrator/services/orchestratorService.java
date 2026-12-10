package com.orchestrator.orchestrator.services;

import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class orchestratorService {
    private final RestTemplate restTemplate;

    
}
