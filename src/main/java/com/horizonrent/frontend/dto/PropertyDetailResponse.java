package com.horizonrent.frontend.dto;

import com.horizonrent.frontend.model.Address;
import com.horizonrent.frontend.model.Amenity;
import com.horizonrent.frontend.model.PropertyStatus;
import com.horizonrent.frontend.model.PropertyType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDetailResponse {
    private Long id;
    private String title;
    private String description;
    private Address address;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    private int squareFeet;
    private PropertyType propertyType;
    private PropertyStatus status;
    private List<Amenity> amenities;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String ownerId;
}
