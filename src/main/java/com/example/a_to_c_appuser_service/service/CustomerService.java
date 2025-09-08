package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;

public interface CustomerService {

    ResponseEntity<ApiResponse<?>> customerSignUp(CustomerDto userDto);

    ResponseEntity<ApiResponse<?>> customerLogin(LoginDto loginDto);
    ResponseEntity<ApiResponse<?>> fetchCustomer(String customerEmailId);
    ResponseEntity<ApiResponse<?>> updateCustomer(UpdateCustomerDto updateCustomerDto);

    ResponseEntity<?> sendForgotPasswordOtp(String customerEmailId);
    ResponseEntity<ApiResponse<?>> verifyOTP(String customerEmailId, String otp);

    ResponseEntity<?> forgotPassword(ForgotPasswordDto forgotPasswordDto);

    ResponseEntity<?> placeOrder(PlaceOrderDto placeOrderDto);

    ResponseEntity<ApiResponse<?>> fetchAllProduct(String category);

    ResponseEntity<ApiResponse<?>> fetchProductById( Long productId);
}
