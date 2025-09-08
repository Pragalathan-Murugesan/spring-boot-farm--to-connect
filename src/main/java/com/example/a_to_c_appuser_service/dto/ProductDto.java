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
public class ProductDto {

    @NotNull(message = "Product name can't be null")
    @NotBlank(message = "Product name can't be null")
    private String name;

    @NotNull(message = "Weight name can't be null")
    @NotBlank(message = "Weight name can't be null")
    private String weight;

    @NotNull(message = "Product description name can't be null")
    @NotBlank(message = "Product description can't be null")
    private String description;

    @NotNull(message = "price name can't be null")
    private Double price;

    @NotNull(message = "quantity name can't be null")
    private Long quantity;

    @NotNull(message = "category name can't be null")
    @NotBlank(message = "category name can't be null")
    private String category;

    @NotNull(message = "Product image can't be null")
    private MultipartFile imageUrl;

}
