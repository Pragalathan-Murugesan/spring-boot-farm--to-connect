package com.example.a_to_c_appuser_service.dto;

import com.example.a_to_c_appuser_service.entity.Customer;
import com.example.a_to_c_appuser_service.entity.Product;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponseDto {

    private Long Rating;

    private String comment;

    private String title;

    private String publicName;

    private Long createdAt;
}
