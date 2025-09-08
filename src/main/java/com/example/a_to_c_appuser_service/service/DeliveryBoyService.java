package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.CustomerDto;
import com.example.a_to_c_appuser_service.dto.DeliveryBoyDto;
import com.example.a_to_c_appuser_service.dto.ForgotPasswordDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface DeliveryBoyService {
    ResponseEntity<ApiResponse<?>> deliveryBoySignUp( DeliveryBoyDto deliveryBoyDto) throws IOException;

    ResponseEntity<ApiResponse<?>> deliveryBoyLogin( LoginDto loginDto);

    ResponseEntity<?> sendForgotPasswordOtp(String farmerEmailId);
    ResponseEntity<ApiResponse<?>> verifyOTP(String farmerEmailId, String otp);

    ResponseEntity<?> forgotPassword(ForgotPasswordDto forgotPasswordDto);

}
