# Phase 2.1 - Frontend Implementation - Detailed Tasks

## TICKET-041: Property API Service (Frontend)

**Priority:** High  
**Story Points:** 3  
**Type:** Feature  
**Estimated Time:** 6 hours

---

### Task 1: Create PropertyApiService Class Structure (30 minutes)

**Description:**  
Set up the basic service structure for property API communication.

**Steps:**
1. Create `PropertyApiService` class in `services` package
2. Add `@Service` annotation
3. Configure RestTemplate or WebClient for HTTP calls
4. Set up base URL configuration
5. Add error handling mechanism
6. Set up logging

**Code Template:**
```java
package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.*;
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
    
    // Methods will be added in subsequent tasks
}
```

**Configuration Class:**
```java
package com.horizonrent.frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ApiConfig {
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

**Acceptance Criteria:**
- [ ] PropertyApiService class is created
- [ ] RestTemplate is injected via constructor
- [ ] Base URL is configurable via application.properties
- [ ] Logger is set up
- [ ] Service compiles without errors

---

### Task 2: Implement getAllProperties Method (1 hour)

**Description:**  
Create method to fetch paginated list of properties from backend.

**Steps:**
1. Create `getAllProperties` method
2. Build URL with query parameters
3. Make GET request to backend
4. Parse response into PagedResponse<PropertyListResponse>
5. Handle errors (network, 404, 500)
6. Add logging
7. Write unit tests

**Code Template:**
```java
public PagedResponse<PropertyListResponse> getAllProperties(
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
```

**PagedPropertyResponse DTO:**
```java
package com.horizonrent.frontend.dto;

import java.util.List;

public class PagedPropertyResponse {
    private List<PropertyListResponse> content;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
    private boolean first;
    private boolean last;
    
    // Constructors, getters, setters
}
```

**Acceptance Criteria:**
- [ ] getAllProperties method is implemented
- [ ] Query parameters are properly encoded
- [ ] Response is parsed into PagedPropertyResponse
- [ ] Network errors are caught and wrapped in ApiException
- [ ] Method logs request and response
- [ ] Unit tests verify successful and error scenarios

---

### Task 3: Implement getPropertyById Method (45 minutes)

**Description:**  
Create method to fetch detailed property information by ID.

**Steps:**
1. Create `getPropertyById` method
2. Build URL with property ID
3. Make GET request
4. Parse response into PropertyDetailResponse
5. Handle 404 errors specifically
6. Add logging
7. Write unit tests

**Code Template:**
```java
public PropertyDetailResponse getPropertyById(Long id) {
    logger.info("Fetching property details for ID: {}", id);
    
    try {
        String url = baseUrl + "/" + id;
        
        PropertyDetailResponse response = restTemplate.getForObject(
                url, PropertyDetailResponse.class);
        
        logger.info("Retrieved property: {}", 
                response != null ? response.getTitle() : "null");
        
        return response;
        
    } catch (HttpClientErrorException.NotFound e) {
        logger.warn("Property not found: {}", id);
        throw new PropertyNotFoundException("Property with ID " + id + " not found");
    } catch (Exception e) {
        logger.error("Error fetching property {}", id, e);
        throw new ApiException("Unable to fetch property details", e);
    }
}
```

**Custom Exception:**
```java
package com.horizonrent.frontend.exception;

public class PropertyNotFoundException extends RuntimeException {
    public PropertyNotFoundException(String message) {
        super(message);
    }
}

public class ApiException extends RuntimeException {
    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

**Acceptance Criteria:**
- [ ] getPropertyById method is implemented
- [ ] Method returns PropertyDetailResponse
- [ ] 404 errors throw PropertyNotFoundException
- [ ] Other errors throw ApiException
- [ ] Method logs request and response
- [ ] Unit tests verify success and error cases

---

### Task 4: Implement searchProperties Method (1.5 hours)

**Description:**  
Create method to search/filter properties based on criteria.

**Steps:**
1. Create `searchProperties` method
2. Accept PropertySearchRequest parameter
3. Build POST request with JSON body
4. Include pagination parameters
5. Parse response
6. Handle validation errors (400)
7. Add logging
8. Write unit tests

**Code Template:**
```java
public PagedPropertyResponse searchProperties(
        PropertySearchRequest searchRequest, int page, int size) {
    
    logger.info("Searching properties with criteria: {}", searchRequest);
    
    try {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/search")
                .queryParam("page", page)
                .queryParam("size", size)
                .toUriString();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<PropertySearchRequest> request = 
                new HttpEntity<>(searchRequest, headers);
        
        ResponseEntity<PagedPropertyResponse> response = restTemplate.postForEntity(
                url, request, PagedPropertyResponse.class);
        
        logger.info("Search returned {} results", 
                response.getBody() != null ? response.getBody().getTotalElements() : 0);
        
        return response.getBody();
        
    } catch (HttpClientErrorException.BadRequest e) {
        logger.warn("Invalid search parameters: {}", e.getMessage());
        throw new InvalidSearchException("Invalid search parameters");
    } catch (Exception e) {
        logger.error("Error searching properties", e);
        throw new ApiException("Unable to search properties", e);
    }
}
```

**PropertySearchRequest DTO:**
```java
package com.horizonrent.frontend.dto;

import java.math.BigDecimal;
import java.util.List;

public class PropertySearchRequest {
    private String keyword;
    private String city;
    private String state;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minBedrooms;
    private Integer maxBedrooms;
    private String propertyType;
    private Integer minSquareFeet;
    private Integer maxSquareFeet;
    private List<String> amenities;
    private String sortBy = "createdAt";
    private String sortOrder = "desc";
    
    // Getters, setters, builder pattern
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private PropertySearchRequest request = new PropertySearchRequest();
        
        public Builder keyword(String keyword) {
            request.keyword = keyword;
            return this;
        }
        
        public Builder city(String city) {
            request.city = city;
            return this;
        }
        
        // ... other builder methods
        
        public PropertySearchRequest build() {
            return request;
        }
    }
}
```

**Acceptance Criteria:**
- [ ] searchProperties method is implemented
- [ ] POST request is properly formatted
- [ ] Search criteria is serialized to JSON
- [ ] Pagination parameters are included
- [ ] Response is parsed correctly
- [ ] 400 errors throw InvalidSearchException
- [ ] Method logs request and response
- [ ] Unit tests verify various search scenarios

---

### Task 5: Implement getFeaturedProperties Method (30 minutes)

**Description:**  
Create method to fetch featured/newest properties.

**Steps:**
1. Create `getFeaturedProperties` method
2. Build URL with limit parameter
3. Make GET request
4. Parse response into List<PropertyListResponse>
5. Handle errors
6. Add logging
7. Write unit tests

**Code Template:**
```java
public List<PropertyListResponse> getFeaturedProperties(int limit) {
    logger.info("Fetching {} featured properties", limit);
    
    try {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/featured")
                .queryParam("limit", limit)
                .toUriString();
        
        PropertyListResponse[] response = restTemplate.getForObject(
                url, PropertyListResponse[].class);
        
        List<PropertyListResponse> properties = response != null 
                ? Arrays.asList(response) 
                : Collections.emptyList();
        
        logger.info("Retrieved {} featured properties", properties.size());
        
        return properties;
        
    } catch (Exception e) {
        logger.error("Error fetching featured properties", e);
        throw new ApiException("Unable to fetch featured properties", e);
    }
}
```

**Acceptance Criteria:**
- [ ] getFeaturedProperties method is implemented
- [ ] Limit parameter is properly sent
- [ ] Response is parsed to List
- [ ] Errors are handled appropriately
- [ ] Method logs request and response
- [ ] Unit tests verify successful fetch

---

### Task 6: Add Response DTOs (1 hour)

**Description:**  
Create all necessary DTO classes for API responses.

**Steps:**
1. Create PropertyListResponse DTO
2. Create PropertyDetailResponse DTO
3. Create Address DTO
4. Create PropertyImage DTO
5. Add Jackson annotations for JSON parsing
6. Add validation where appropriate
7. Write tests for DTO serialization

**PropertyListResponse:**
```java
package com.horizonrent.frontend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class PropertyListResponse {
    private Long id;
    private String title;
    private String city;
    private String state;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    
    @JsonProperty("squareFeet")
    private Integer squareFeet;
    
    @JsonProperty("propertyType")
    private String propertyType;
    
    @JsonProperty("primaryImageUrl")
    private String primaryImageUrl;
    
    private String status;
    
    // Constructors, getters, setters
}
```

**PropertyDetailResponse:**
```java
package com.horizonrent.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PropertyDetailResponse {
    private Long id;
    private String title;
    private String description;
    private Address address;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer squareFeet;
    private String propertyType;
    private String status;
    private List<String> amenities;
    private List<PropertyImage> images;
    private LocalDateTime createdAt;
    
    // Constructors, getters, setters
}

public class Address {
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    
    // Constructors, getters, setters
}

public class PropertyImage {
    private String url;
    private String description;
    
    // Constructors, getters, setters
}
```

**Acceptance Criteria:**
- [ ] All DTO classes are created
- [ ] Jackson annotations for proper JSON mapping
- [ ] Field names match backend response
- [ ] DTOs have proper constructors and getters/setters
- [ ] Tests verify JSON deserialization works

---

### Task 7: Add Error Handling and Retry Logic (1 hour)

**Description:**  
Implement robust error handling and optional retry mechanism.

**Steps:**
1. Create custom exception classes
2. Add retry logic for network failures
3. Add timeout configuration
4. Handle different HTTP status codes
5. Create user-friendly error messages
6. Add circuit breaker pattern (optional)
7. Write tests for error scenarios

**Error Handler:**
```java
package com.horizonrent.frontend.service;

import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.ResourceAccessException;

@Service
public class PropertyApiService {
    
    @Retryable(
        value = {ResourceAccessException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000)
    )
    public PagedPropertyResponse getAllPropertiesWithRetry(
            int page, int size, String sortBy, String sortOrder) {
        return getAllProperties(page, size, sortBy, sortOrder);
    }
    
    private void handleHttpError(HttpClientErrorException e) {
        switch (e.getStatusCode()) {
            case BAD_REQUEST:
                throw new InvalidRequestException("Invalid request parameters");
            case NOT_FOUND:
                throw new PropertyNotFoundException("Property not found");
            case INTERNAL_SERVER_ERROR:
                throw new ApiException("Server error, please try again later");
            default:
                throw new ApiException("Unexpected error occurred");
        }
    }
}
```

**Retry Configuration:**
```java
package com.horizonrent.frontend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@EnableRetry
public class RetryConfig {
    // Retry configuration
}
```

**Acceptance Criteria:**
- [ ] Custom exceptions are created
- [ ] Retry logic is implemented for network failures
- [ ] Timeout is configurable
- [ ] Different HTTP status codes are handled
- [ ] Error messages are user-friendly
- [ ] Tests verify retry and error handling

---

### Task 8: Write Unit Tests (1.5 hours)

**Description:**  
Create comprehensive unit tests for PropertyApiService.

**Steps:**
1. Create PropertyApiServiceTest class
2. Mock RestTemplate
3. Test getAllProperties success scenario
4. Test getAllProperties with network error
5. Test getPropertyById success and not found
6. Test searchProperties with various criteria
7. Test getFeaturedProperties
8. Test error handling and retry logic
9. Achieve 90%+ code coverage

**Test Template:**
```java
package com.horizonrent.frontend.service;

import com.horizonrent.frontend.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyApiServiceTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private PropertyApiService propertyApiService;
    
    private PropertyListResponse sampleProperty;
    private PagedPropertyResponse pagedResponse;
    
    @BeforeEach
    void setUp() {
        sampleProperty = createSampleProperty();
        pagedResponse = createPagedResponse();
    }
    
    @Test
    void getAllProperties_Success_ReturnsPagedResponse() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(PagedPropertyResponse.class)))
            .thenReturn(pagedResponse);
        
        // Act
        PagedPropertyResponse result = propertyApiService.getAllProperties(0, 10, "price", "asc");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Modern Apartment", result.getContent().get(0).getTitle());
        
        verify(restTemplate, times(1)).getForObject(anyString(), eq(PagedPropertyResponse.class));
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
    
    @Test
    void getPropertyById_Success_ReturnsProperty() {
        // Arrange
        PropertyDetailResponse detailResponse = new PropertyDetailResponse();
        detailResponse.setId(1L);
        detailResponse.setTitle("Modern Apartment");
        
        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
            .thenReturn(detailResponse);
        
        // Act
        PropertyDetailResponse result = propertyApiService.getPropertyById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Modern Apartment", result.getTitle());
    }
    
    @Test
    void getPropertyById_NotFound_ThrowsPropertyNotFoundException() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(PropertyDetailResponse.class)))
            .thenThrow(HttpClientErrorException.NotFound.create(
                HttpStatus.NOT_FOUND, "Not Found", null, null, null));
        
        // Act & Assert
        assertThrows(PropertyNotFoundException.class, () -> {
            propertyApiService.getPropertyById(999L);
        });
    }
    
    @Test
    void searchProperties_WithCriteria_ReturnsResults() {
        // Arrange
        PropertySearchRequest searchRequest = PropertySearchRequest.builder()
            .city("Austin")
            .minPrice(BigDecimal.valueOf(1000))
            .maxPrice(BigDecimal.valueOf(3000))
            .build();
        
        when(restTemplate.postForEntity(anyString(), any(), eq(PagedPropertyResponse.class)))
            .thenReturn(ResponseEntity.ok(pagedResponse));
        
        // Act
        PagedPropertyResponse result = propertyApiService.searchProperties(searchRequest, 0, 10);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }
    
    @Test
    void getFeaturedProperties_Success_ReturnsList() {
        // Arrange
        PropertyListResponse[] array = {sampleProperty};
        when(restTemplate.getForObject(anyString(), eq(PropertyListResponse[].class)))
            .thenReturn(array);
        
        // Act
        List<PropertyListResponse> result = propertyApiService.getFeaturedProperties(10);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Modern Apartment", result.get(0).getTitle());
    }
    
    private PropertyListResponse createSampleProperty() {
        PropertyListResponse property = new PropertyListResponse();
        property.setId(1L);
        property.setTitle("Modern Apartment");
        property.setCity("Austin");
        property.setState("TX");
        property.setPrice(BigDecimal.valueOf(2500));
        property.setBedrooms(2);
        property.setBathrooms(2);
        return property;
    }
    
    private PagedPropertyResponse createPagedResponse() {
        PagedPropertyResponse response = new PagedPropertyResponse();
        response.setContent(List.of(sampleProperty));
        response.setTotalElements(1);
        response.setTotalPages(1);
        response.setCurrentPage(0);
        response.setPageSize(10);
        return response;
    }
}
```

**Acceptance Criteria:**
- [ ] All service methods have unit tests
- [ ] Success scenarios are tested
- [ ] Error scenarios are tested
- [ ] Edge cases are covered
- [ ] Mocks are properly configured
- [ ] Code coverage is 90%+
- [ ] All tests pass

