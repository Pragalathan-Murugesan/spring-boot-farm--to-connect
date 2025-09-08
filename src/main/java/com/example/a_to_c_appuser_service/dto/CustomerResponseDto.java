package com.example.a_to_c_appuser_service.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResponseDto {
    private String firstName;
    private String lastName;
    private String emailId;
    private String mobileNumber;
    private Integer age;
    private Double lat;
    private Double lng;
    private String address;
    private Long id;
}
