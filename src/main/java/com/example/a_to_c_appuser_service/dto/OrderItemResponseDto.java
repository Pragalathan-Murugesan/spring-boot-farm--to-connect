package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderItemResponseDto {

    private Long orderId;
    private Long farmerId;
    private Long orderItemId;
    private Double totalAmount;
    private String orderStatus;
    private String paymentStatus;
    private String address;
    private Long productId;
    private String productName;
    private Double price;
    private Long quantity;
}
