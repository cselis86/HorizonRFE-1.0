package com.horizonrent.frontend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Amenity {
    private Long id;
    private String name;

    public Amenity(String name) {
        this.name = name;
    }
}
