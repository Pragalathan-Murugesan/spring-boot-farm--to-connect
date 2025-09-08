package com.example.a_to_c_appuser_service.controller;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.*;
import com.example.a_to_c_appuser_service.service.CustomerService;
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
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
@Validated
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> customerSignUp(@Valid @RequestBody CustomerDto userDto){
       return customerService.customerSignUp(userDto);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> customerLogin(@Valid @RequestBody LoginDto loginDto){
        return customerService.customerLogin(loginDto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @GetMapping("/access/logout1")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @GetMapping("/access/fetch/customer")
    public ResponseEntity<?> fetchCustomer(@Valid @NotNull(message = "customerEmailId can't be null") @NotEmpty(message = "customerEmailId can't be empty") @RequestParam(value = "customerEmailId") String customerEmailId) {
        return customerService.fetchCustomer(customerEmailId);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @PutMapping("/access/update/customer")
    public ResponseEntity<?> updateCustomer(@Valid @RequestBody UpdateCustomerDto updateCustomerDto) {
        return customerService.updateCustomer(updateCustomerDto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @PostMapping("/access/place/order")
    public ResponseEntity<?> placeOrder(@Valid @RequestBody PlaceOrderDto placeOrderDto) {
        return customerService.placeOrder(placeOrderDto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @GetMapping(value = "/access/fetch/all/product")
    public ResponseEntity<ApiResponse<?>> fetchAllProduct(@Valid @NotNull(message = "category can't be null") @NotEmpty(message = "category can't be empty") @RequestParam(value = "category") String category) throws IOException {
        return customerService.fetchAllProduct(category);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @GetMapping(value = "/access/fetch/product")
    public ResponseEntity<ApiResponse<?>> fetchProductById(@Valid @NotNull(message = "productId can't be null") @RequestParam(value = "productId") Long productId) throws IOException {
        return customerService.fetchProductById(productId);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @PutMapping("/access/forgot/otp")
    public ResponseEntity<?> sendForgotPasswordOtp(@Valid @NotNull(message = "customerEmailId can't be null") @NotEmpty(message = "customerEmailId can't be empty") @RequestParam(value = "customerEmailId") String customerEmailId) {
        return customerService.sendForgotPasswordOtp(customerEmailId);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @PutMapping("/access/forgot/password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {
        return customerService.forgotPassword(forgotPasswordDto);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'CUSTOMER')")
    @PutMapping("/access/verify/otp")
    public ResponseEntity<?> verifyOtp(@Valid @NotNull(message = "customerEmailId can't be null") @NotEmpty(message = "customerEmailId can't be empty") @RequestParam(value = "customerEmailId") String customerEmailId,  @NotNull(message = "otp can't be null") @NotEmpty(message = "otp can't be empty") @RequestParam(value = "otp") String otp) {
        return customerService.verifyOTP(customerEmailId,otp);
    }
}
