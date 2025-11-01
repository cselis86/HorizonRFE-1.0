package com.horizonrent.frontend.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PropertyDetailResponse {
    private Long id;
    private String title;
    private String description;
    private Address address;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer squareFeet;
    private PropertyType propertyType;
    private PropertyStatus status;
    private List<Amenity> amenities;
    private List<PropertyImage> images;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
