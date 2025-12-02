package com.horizon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertySeekerDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
}
