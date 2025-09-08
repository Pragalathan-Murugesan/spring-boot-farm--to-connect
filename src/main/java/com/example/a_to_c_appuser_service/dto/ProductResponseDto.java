package com.example.a_to_c_appuser_service.dto;

import com.example.a_to_c_appuser_service.entity.Review;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {
    private Long id;

    private String name;
    private String description;
    private Double price;
    private Long quantity;
    private Long soldCount;
    private Long farmerId;
    private String category;
    private String imageUrl;
    private String weight;
    private Boolean isActive;
    private String farmerName;
    private String farmerEmail;
    private List<ReviewResponseDto> reviews;
}
