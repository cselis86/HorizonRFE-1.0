package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.dto.PropertyDetailResponse;
import com.horizonrent.frontend.dto.PropertyListResponse;
import com.horizonrent.frontend.dto.PropertySearchRequest;
import com.horizonrent.frontend.exception.ApiException;
import com.horizonrent.frontend.exception.PropertyNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyApiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PropertyApiService propertyApiService;

    @BeforeEach
    void setUp() {
        // No need to manually set baseUrl if using @InjectMocks and constructor injection
        // The @Value annotation in PropertyApiService will handle it.
    }

    @Test
    void getAllProperties_Success_ReturnsPagedResponse() {
        // Arrange
        PagedPropertyResponse<PropertyListResponse> expectedResponse = new PagedPropertyResponse<>();
        expectedResponse.setContent(Collections.singletonList(new PropertyListResponse()));
        ResponseEntity<PagedPropertyResponse<PropertyListResponse>> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        PagedPropertyResponse<PropertyListResponse> actualResponse = propertyApiService.getAllProperties(0, 10, "price", "asc");

        // Assert
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getContent()).hasSize(1);
    }

    @Test
    void getAllProperties_NetworkError_ThrowsApiException() {
        // Arrange
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class)))
                .thenThrow(new ResourceAccessException("Network error"));

        // Act & Assert
        assertThrows(ApiException.class, () -> {
            propertyApiService.getAllProperties(0, 10, "price", "asc");
        });
    }

    @Test
    void getPropertyById_Success_ReturnsPropertyDetailResponse() {
        // Arrange
        PropertyDetailResponse expectedResponse = new PropertyDetailResponse();
        expectedResponse.setId(1L);

        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
                .thenReturn(expectedResponse);

        // Act
        PropertyDetailResponse actualResponse = propertyApiService.getPropertyById(1L);

        // Assert
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getId()).isEqualTo(1L);
    }

    @Test
    void getPropertyById_NotFound_ThrowsPropertyNotFoundException() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // Act & Assert
        assertThrows(PropertyNotFoundException.class, () -> {
            propertyApiService.getPropertyById(1L);
        });
    }

    @Test
    void searchProperties_Success_ReturnsPagedResponse() {
        // Arrange
        PagedPropertyResponse<PropertyListResponse> expectedResponse = new PagedPropertyResponse<>();
        expectedResponse.setContent(Collections.singletonList(new PropertyListResponse()));
        ResponseEntity<PagedPropertyResponse<PropertyListResponse>> responseEntity = new ResponseEntity<>(expectedResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(org.springframework.http.HttpEntity.class),
                any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        PagedPropertyResponse<PropertyListResponse> actualResponse = propertyApiService.searchProperties(new PropertySearchRequest(), 0, 10);

        // Assert
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getContent()).hasSize(1);
    }

    @Test
    void getFeaturedProperties_Success_ReturnsListOfPropertyListResponse() {
        // Arrange
        PropertyListResponse[] expectedResponse = {new PropertyListResponse()};
        when(restTemplate.getForObject(anyString(), eq(PropertyListResponse[].class)))
                .thenReturn(expectedResponse);

        // Act
        List<PropertyListResponse> actualResponse = propertyApiService.getFeaturedProperties(5);

        // Assert
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse).hasSize(1);
    }
}