package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.dto.PropertyDetailResponse;
import com.horizonrent.frontend.dto.PropertyListResponse;
import com.horizonrent.frontend.dto.PropertyRequest;
import com.horizonrent.frontend.dto.PropertySearchRequest;
import com.horizonrent.frontend.exception.ApiException;
import com.horizonrent.frontend.exception.PropertyNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

    public PagedPropertyResponse<PropertyListResponse> getAllProperties(
            int page, int size, String sortBy, String sortOrder) {

        logger.info("Fetching properties - page: {}, size: {}", page, size);

        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("page", page)
                    .queryParam("size", size)
                    .queryParam("sortBy", sortBy)
                    .queryParam("sortOrder", sortOrder)
                    .toUriString();

            ResponseEntity<PagedPropertyResponse<PropertyListResponse>> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<PagedPropertyResponse<PropertyListResponse>>() {});

            PagedPropertyResponse<PropertyListResponse> response = responseEntity.getBody();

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

    public PropertyDetailResponse getPropertyById(Long id) {
        logger.info("Fetching property with id: {}", id);
        try {
            String url = baseUrl + "/" + id;
            PropertyDetailResponse response = restTemplate.getForObject(url, PropertyDetailResponse.class);
            logger.info("Retrieved property with id: {}", id);
            return response;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == org.springframework.http.HttpStatus.NOT_FOUND) {
                logger.error("Property with id {} not found", id, e);
                throw new PropertyNotFoundException("Property not found: " + id, e);
            }
            logger.error("Error fetching property with id: {}", id, e);
            throw new ApiException("Network error while fetching property with id: " + id, e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching property with id: {}", id, e);
            throw new ApiException("Unexpected error while fetching property with id: " + id, e);
        }
    }

    public PagedPropertyResponse<PropertyListResponse> searchProperties(PropertySearchRequest request, int page, int size) {
        logger.info("Searching properties with criteria: {}", request);
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/search")
                    .queryParam("page", page)
                    .queryParam("size", size)
                    .toUriString();

            ResponseEntity<PagedPropertyResponse<PropertyListResponse>> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new org.springframework.http.HttpEntity<>(request),
                    new ParameterizedTypeReference<PagedPropertyResponse<PropertyListResponse>>() {});

            PagedPropertyResponse<PropertyListResponse> response = responseEntity.getBody();

            logger.info("Retrieved {} properties from search", response != null ? response.getContent().size() : 0);
            return response;
        } catch (Exception e) {
            logger.error("Error searching properties", e);
            throw new ApiException("Network error while searching properties", e);
        }
    }

    public List<PropertyListResponse> getFeaturedProperties(int limit) {
        logger.info("Fetching featured properties with limit: {}", limit);
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/featured")
                    .queryParam("limit", limit)
                    .toUriString();

            PropertyListResponse[] response = restTemplate.getForObject(url, PropertyListResponse[].class);

            if (response == null) {
                return Collections.emptyList();
            }

            logger.info("Retrieved {} featured properties", response.length);
            return Arrays.asList(response);
        } catch (Exception e) {
            logger.error("Error fetching featured properties", e);
            throw new ApiException("Network error while fetching featured properties", e);
        }
    }

    public PropertyDetailResponse createProperty(PropertyRequest propertyRequest) {
        logger.info("Creating new property: {}", propertyRequest.getTitle());
        try {
            ResponseEntity<PropertyDetailResponse> responseEntity = restTemplate.postForEntity(
                    baseUrl,
                    propertyRequest,
                    PropertyDetailResponse.class);
            
            PropertyDetailResponse createdProperty = responseEntity.getBody();
            logger.info("Property created successfully with id: {}", createdProperty != null ? createdProperty.getId() : "N/A");
            return createdProperty;
        } catch (HttpClientErrorException e) {
            logger.error("Error creating property: {} - {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new ApiException("Error creating property: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            logger.error("Unexpected error creating property", e);
            throw new ApiException("Unexpected error while creating property", e);
        }
    }
}
