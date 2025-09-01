package com.example.a_to_c_appuser_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {
    private Long id;

    private String name;
    private String description;
    private Double price;
    private Long quantity;
    private String category;
    private String imageUrl;
    private Boolean isActive;
    private Long createdAt;
    private Long updateAt;
    private String farmerName;
    private String farmerEmail;
}
