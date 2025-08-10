package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.FarmerDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.ProductDto;
import com.example.a_to_c_appuser_service.dto.ProductUpdateDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface FarmerService {
    ResponseEntity<ApiResponse<?>> farmerSignUp(FarmerDto farmerPayload) throws IOException;

    ResponseEntity<ApiResponse<?>> farmerLogin( LoginDto loginDto);

    ResponseEntity<ApiResponse<?>> addProduct( ProductDto productPayload) throws IOException;

    ResponseEntity<ApiResponse<?>> fetchAllProduct(String farmerEmailId);

    ResponseEntity<ApiResponse<?>> fetchProductById(Long productId);

    ResponseEntity<ApiResponse<?>> updateProduct(ProductUpdateDto productUpdatePayload) throws IOException;
}
