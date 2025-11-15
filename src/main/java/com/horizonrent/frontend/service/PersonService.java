package com.horizonrent.frontend.service;

import com.horizon.dto.PropertyOwnerDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class PersonService {

    private final RestTemplate restTemplate;
    private final String backendUrl;

    public PersonService(RestTemplate restTemplate, @Value("${app.backend.url}") String backendUrl) {
        this.restTemplate = restTemplate;
        this.backendUrl = backendUrl;
    }

    public List<PropertyOwnerDTO> getOwners() {
        String url = backendUrl + "/api/owners";
        PropertyOwnerDTO[] owners = restTemplate.getForObject(url, PropertyOwnerDTO[].class);
        return Arrays.asList(owners);
    }
}
