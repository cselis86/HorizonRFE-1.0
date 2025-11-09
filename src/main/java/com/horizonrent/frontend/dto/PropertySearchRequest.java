package com.horizonrent.frontend.dto;

import com.horizonrent.frontend.model.PropertyType;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PropertySearchRequest {
    private String keyword;
    private String city;
    private String state;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minBedrooms;
    private Integer maxBedrooms;
    private PropertyType propertyType;
    private Integer minSquareFeet;
    private Integer maxSquareFeet;
    private List<String> amenities;
    private String sortBy = "createdAt";
    private String sortOrder = "desc";
}
