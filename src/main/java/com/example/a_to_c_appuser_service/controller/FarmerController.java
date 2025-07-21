package com.example.a_to_c_appuser_service.controller;


import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.FarmerDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.ProductDto;
import com.example.a_to_c_appuser_service.service.FarmerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/farmer")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Validated
public class FarmerController {

    private final FarmerService farmerService;

    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<?>> farmerSignUp(@Valid @ModelAttribute  FarmerDto farmerPayload) throws IOException {
        return farmerService.farmerSignUp(farmerPayload);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> farmerLogin(@Valid @RequestBody LoginDto loginDto){
        return farmerService.farmerLogin(loginDto);
    }

    @PreAuthorize("hasAnyAuthority('FARMER')")
    @PostMapping(value = "/access/add/product", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<?>> addProduct(@Valid @ModelAttribute ProductDto productPayload) throws IOException {
        return farmerService.addProduct(productPayload);
    }


}
