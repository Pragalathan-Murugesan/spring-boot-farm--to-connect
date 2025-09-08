package com.example.a_to_c_appuser_service.service;

import com.drew.imaging.ImageProcessingException;
import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface FarmerService {
    ResponseEntity<ApiResponse<?>> farmerSignUp(FarmerDto farmerPayload) throws IOException, TesseractException, ImageProcessingException;

    ResponseEntity<ApiResponse<?>> farmerLogin( LoginDto loginDto);

    ResponseEntity<ApiResponse<?>> addProduct( ProductDto productPayload) throws IOException;

    ResponseEntity<ApiResponse<?>> fetchAllProduct(String farmerEmailId);
    ResponseEntity<ApiResponse<?>> deleteProduct(Long productId, Long farmerId);

    ResponseEntity<ApiResponse<?>> fetchProductById(Long productId);

    ResponseEntity<ApiResponse<?>> updateProduct(ProductUpdateDto productUpdatePayload) throws IOException;

    ResponseEntity<ApiResponse<?>> updateFarmer(UpdateFarmerDto updateFarmerDto) throws IOException;

    ResponseEntity<ApiResponse<?>> fetchFarmer(String farmerEmailId);

    ResponseEntity<ApiResponse<?>> fetchFarmerStatus(String farmerEmailId, String role);

    ResponseEntity<?> sendForgotPasswordOtp(String farmerEmailId);
    ResponseEntity<ApiResponse<?>> verifyOTP(String farmerEmailId, String otp);

    ResponseEntity<?> forgotPassword(ForgotPasswordDto forgotPasswordDto);

    ResponseEntity<ApiResponse<?>> fetchOrders(Long farmerId,String orderStatus);
    ResponseEntity<ApiResponse<?>> updateOrderStatus(Long orderId, String orderStatus);

}
