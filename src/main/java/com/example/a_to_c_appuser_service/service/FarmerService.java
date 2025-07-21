package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.FarmerDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.ProductDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface FarmerService {
    ResponseEntity<ApiResponse<?>> farmerSignUp(FarmerDto farmerPayload) throws IOException;

    ResponseEntity<ApiResponse<?>> farmerLogin( LoginDto loginDto);

    ResponseEntity<ApiResponse<?>> addProduct( ProductDto productPayload) throws IOException;
}
