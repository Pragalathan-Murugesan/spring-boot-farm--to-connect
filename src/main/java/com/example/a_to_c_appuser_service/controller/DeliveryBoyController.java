package com.example.a_to_c_appuser_service.controller;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.CustomerDto;
import com.example.a_to_c_appuser_service.dto.DeliveryBoyDto;
import com.example.a_to_c_appuser_service.dto.ForgotPasswordDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.service.DeliveryBoyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("api/delivery")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
@Validated
public class DeliveryBoyController {

    private DeliveryBoyService deliveryBoyService;


    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> deliveryBoySignUp(@Valid  @ModelAttribute DeliveryBoyDto deliveryBoyDto) throws IOException {
        return deliveryBoyService.deliveryBoySignUp(deliveryBoyDto);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> deliveryBoyLogin(@Valid @RequestBody LoginDto loginDto){
        return deliveryBoyService.deliveryBoyLogin(loginDto);
    }

    @PreAuthorize("hasAnyAuthority('DELIVERYBOY')")
    @PutMapping("/access/forgot/otp")
    public ResponseEntity<?> sendForgotPasswordOtp(@Valid @NotNull(message = "farmerEmailId can't be null") @NotEmpty(message = "farmerEmailId can't be empty") @RequestParam(value = "farmerEmailId") String farmerEmailId) {
        return deliveryBoyService.sendForgotPasswordOtp(farmerEmailId);
    }

    @PreAuthorize("hasAnyAuthority('DELIVERYBOY')")
    @PutMapping("/access/forgot/password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {
        return deliveryBoyService.forgotPassword(forgotPasswordDto);
    }

    @PreAuthorize("hasAnyAuthority('DELIVERYBOY')")
    @PutMapping("/access/verify/otp")
    public ResponseEntity<?> verifyOtp(@Valid @NotNull(message = "farmerEmailId can't be null") @NotEmpty(message = "farmerEmailId can't be empty") @RequestParam(value = "farmerEmailId") String farmerEmailId, @NotNull(message = "otp can't be null") @NotEmpty(message = "otp can't be empty") @RequestParam(value = "otp") String otp) {
        return deliveryBoyService.verifyOTP(farmerEmailId, otp);
    }
}
