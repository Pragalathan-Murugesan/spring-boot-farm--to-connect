package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlaceOrderDto {

    @NotNull(message = "ProductId can't be null")
    @Positive(message = "ProductId must be greater than 0")
    private Long productId;

    @NotNull(message = "FarmerId can't be null")
    @Positive(message = "FarmerId must be greater than 0")
    private Long farmerId;

    @NotNull(message = "TotalAmount can't be null")
    @Positive(message = "TotalAmount must be greater than 0")
    private Double totalAmount;

    @NotNull(message = "DeliveryAddress can't be null")
    @NotBlank(message = "DeliveryAddress can't be null")
    private String deliveryAddress;

    @NotNull(message = "Quantity can't be null")
    @Positive(message = "Quantity must be greater than 0")
    private Long quantity;

    @NotNull(message = "Price can't be null")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Lat can't be null")
    @Positive(message = "Lat must be greater than 0")
    private Double lat;

    @NotNull(message = "Lang can't be null")
    @Positive(message = "Lang must be greater than 0")
    private Double lng;
}
