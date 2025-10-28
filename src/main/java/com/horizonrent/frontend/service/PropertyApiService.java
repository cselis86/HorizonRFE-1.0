package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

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

    public PagedPropertyResponse getAllProperties(
            int page, int size, String sortBy, String sortOrder) {

        logger.info("Fetching properties - page: {}, size: {}", page, size);

        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("page", page)
                    .queryParam("size", size)
                    .queryParam("sortBy", sortBy)
                    .queryParam("sortOrder", sortOrder)
                    .toUriString();

            PagedPropertyResponse response = restTemplate.getForObject(
                    url, PagedPropertyResponse.class);

            logger.info("Retrieved {} properties",
                    response != null ? response.getContent().size() : 0);

            return response;

        } catch (HttpClientErrorException.NotFound e) {
            logger.error("Properties endpoint not found", e);
            throw new ApiException("Unable to fetch properties", e);
        } catch (Exception e) {
            logger.error("Error fetching properties", e);
            throw new ApiException("Network error while fetching properties", e);
        }
    }
}
