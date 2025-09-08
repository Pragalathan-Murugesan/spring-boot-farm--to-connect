package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductUpdateDto {

    private Long id;
    private String name;
    private String description;
    private String weight;
    private Double price;
    private Long quantity;
    private String category;
    private MultipartFile imageUrl;

}
