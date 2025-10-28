package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.dto.PropertyListResponse;
import com.horizonrent.frontend.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = com.horizon.Application.class)
class PropertyApiServiceTest {

    @Autowired
    private PropertyApiService propertyApiService;

    @MockBean
    private RestTemplate restTemplate;

    @Test
    void propertyApiService_IsNotNull() {
        assertThat(propertyApiService).isNotNull();
    }

    @Test
    void getAllProperties_Success_ReturnsPagedResponse() {
        // Arrange
        PagedPropertyResponse expectedResponse = new PagedPropertyResponse();
        expectedResponse.setContent(Collections.singletonList(new PropertyListResponse()));
        when(restTemplate.getForObject(anyString(), eq(PagedPropertyResponse.class)))
                .thenReturn(expectedResponse);

        // Act
        PagedPropertyResponse actualResponse = propertyApiService.getAllProperties(0, 10, "price", "asc");

        // Assert
        assertThat(actualResponse).isNotNull();
        assertThat(actualResponse.getContent()).hasSize(1);
    }

    @Test
    void getAllProperties_NetworkError_ThrowsApiException() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(PagedPropertyResponse.class)))
                .thenThrow(new ResourceAccessException("Network error"));

        // Act & Assert
        assertThrows(ApiException.class, () -> {
            propertyApiService.getAllProperties(0, 10, "price", "asc");
        });
    }
}
