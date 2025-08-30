package com.example.a_to_c_appuser_service.controller;


import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.*;
import com.example.a_to_c_appuser_service.service.FarmerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/farmer")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
@Validated
public class FarmerController {

    private final FarmerService farmerService;

    @PostMapping(value = "/signup")
    public ResponseEntity<ApiResponse<?>> farmerSignUp(@Valid @ModelAttribute  FarmerDto farmerPayload) throws IOException {
        return farmerService.farmerSignUp(farmerPayload);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> farmerLogin(@Valid @RequestBody LoginDto loginDto){
        return farmerService.farmerLogin(loginDto);
    }

    @GetMapping(value = "/fetch/status")
    public ResponseEntity<ApiResponse<?>> fetchFarmerStatus(@Valid @NotNull(message = "farmerEmailId can't be null") @NotEmpty(message = "farmerEmailId can't be empty") @RequestParam(value = "farmerEmailId") String farmerEmailId) throws IOException {
        return farmerService.fetchFarmerStatus(farmerEmailId);
    }

    @PreAuthorize("hasAnyAuthority('FARMER')")
    @PostMapping(value = "/access/add/product")
    public ResponseEntity<ApiResponse<?>> addProduct(@Valid @ModelAttribute ProductDto productPayload) throws IOException {
        return farmerService.addProduct(productPayload);
    }

    public ResponseEntity<ApiResponse<?>> updateFarmerProfile(@Valid @ModelAttribute UpdateFarmerDto updateFarmerDto) throws IOException{
        return farmerService.updateFarmer(updateFarmerDto);
    }

    @PreAuthorize("hasAnyAuthority('FARMER')")
    @PutMapping(value = "/access/update/product")
    public ResponseEntity<ApiResponse<?>> updateProduct(@Valid @ModelAttribute ProductUpdateDto productUpdatePayload) throws IOException {
        return farmerService.updateProduct(productUpdatePayload);
    }
    @PreAuthorize("hasAnyAuthority('FARMER')")
    @GetMapping(value = "/access/fetch")
    public ResponseEntity<ApiResponse<?>> fetchFarmer(@Valid @NotNull(message = "farmerEmailId can't be null") @NotEmpty(message = "farmerEmailId can't be empty") @RequestParam(value = "farmerEmailId") String farmerEmailId) throws IOException {
        return farmerService.fetchFarmer(farmerEmailId);
    }
    @PreAuthorize("hasAnyAuthority('FARMER')")
    @GetMapping(value = "/access/fetch/all/product")
    public ResponseEntity<ApiResponse<?>> fetchAllProduct(@Valid @NotNull(message = "farmerEmailId can't be null") @NotEmpty(message = "farmerEmailId can't be empty") @RequestParam(value = "farmerEmailId") String farmerEmailId) throws IOException {
        return farmerService.fetchAllProduct(farmerEmailId);
    }
    @PreAuthorize("hasAnyAuthority('FARMER')")
    @GetMapping(value = "/access/fetch/product")
    public ResponseEntity<ApiResponse<?>> fetchProductById(@Valid @NotNull(message = "productId can't be null") @RequestParam(value = "productId") Long productId) throws IOException {
        return farmerService.fetchProductById(productId);
    }

}
