package com.horizonrent.frontend.service;

import com.horizon.dto.PropertySeekerDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class PropertySeekerService {

    private final RestTemplate restTemplate;
    private final String backendUrl;

    public PropertySeekerService(RestTemplate restTemplate, @Value("${app.backend.url}") String backendUrl) {
        this.restTemplate = restTemplate;
        this.backendUrl = backendUrl;
    }

    public List<PropertySeekerDTO> getSeekers() {
        String url = backendUrl + "/api/seekers";
        PropertySeekerDTO[] seekers = restTemplate.getForObject(url, PropertySeekerDTO[].class);
        return Arrays.asList(seekers);
    }

    public PropertySeekerDTO createSeeker(PropertySeekerDTO seekerDTO) {
        String url = backendUrl + "/api/seekers";
        return restTemplate.postForObject(url, seekerDTO, PropertySeekerDTO.class);
    }

    public PropertySeekerDTO updateSeeker(String id, PropertySeekerDTO seekerDTO) {
        String url = backendUrl + "/api/seekers/" + id;
        restTemplate.put(url, seekerDTO);
        return seekerDTO;
    }

    public void deleteSeeker(String id) {
        String url = backendUrl + "/api/seekers/" + id;
        restTemplate.delete(url);
    }
}
