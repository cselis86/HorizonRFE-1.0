package com.horizonrent.frontend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PropertyApiService {

    private static final Logger logger = LoggerFactory.getLogger(PropertyApiService.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PropertyApiService(
            RestTemplate restTemplate,
            @Value("${api.backend.url:http://localhost:8080}") String backendUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = backendUrl + "/api/properties";
    }

    // Methods will be added in subsequent tasks
}
