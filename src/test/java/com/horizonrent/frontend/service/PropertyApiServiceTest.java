package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.*;
import com.horizonrent.frontend.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PropertyApiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PropertyApiService propertyApiService;

    @BeforeEach
    void setUp() {
        propertyApiService = new PropertyApiService(restTemplate, "http://localhost:8080/api/properties");
    }

    @Test
    void getAllProperties_Success_ReturnsPagedResponse() {
        PagedPropertyResponse expectedResponse = new PagedPropertyResponse();
        expectedResponse.setContent(Collections.singletonList(new PropertyListResponse()));

        when(restTemplate.getForObject(anyString(), eq(PagedPropertyResponse.class)))
            .thenReturn(expectedResponse);

        var actualResponse = propertyApiService.getAllProperties(0, 10, "price", "asc");

        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getContent()).hasSize(1);
    }

    @Test
    void getAllProperties_NetworkError_ThrowsApiException() {
        when(restTemplate.getForObject(anyString(), eq(PagedPropertyResponse.class)))
            .thenThrow(new ResourceAccessException("Network error"));

        assertThrows(ApiException.class,
            () -> propertyApiService.getAllProperties(0, 10, "price", "asc"));
    }

    @Test
    void getPropertyById_Success_ReturnsPropertyDetailResponse() {
        PropertyDetailResponse expectedResponse = new PropertyDetailResponse();
        expectedResponse.setId(1L);

        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
            .thenReturn(expectedResponse);

        var actualResponse = propertyApiService.getPropertyById(1L);

        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getId()).isEqualTo(1L);
    }

    @Test
    void getPropertyById_NotFound_ThrowsPropertyNotFoundException() {
        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        assertThrows(PropertyNotFoundException.class,
            () -> propertyApiService.getPropertyById(1L));
    }

    @Test
    void searchProperties_Success_ReturnsPagedResponse() {
        PagedPropertyResponse expectedResponse = new PagedPropertyResponse();
        expectedResponse.setContent(Collections.singletonList(new PropertyListResponse()));

        when(restTemplate.postForObject(anyString(), any(PropertySearchRequest.class), eq(PagedPropertyResponse.class)))
            .thenReturn(expectedResponse);

        var actualResponse = propertyApiService.searchProperties(new PropertySearchRequest(), 0, 10);

        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getContent()).hasSize(1);
    }

    @Test
    void getFeaturedProperties_Success_ReturnsListOfPropertyListResponse() {
        PropertyListResponse[] expectedResponse = { new PropertyListResponse() };
        when(restTemplate.getForObject(anyString(), eq(PropertyListResponse[].class)))
            .thenReturn(expectedResponse);

        List<PropertyListResponse> actualResponse = propertyApiService.getFeaturedProperties(5);

        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse).hasSize(1);
    }
}
