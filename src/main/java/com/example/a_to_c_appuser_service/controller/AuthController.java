package com.example.a_to_c_appuser_service.controller;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.CustomerDto;
import com.example.a_to_c_appuser_service.service.CustomerService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class AuthController {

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
    @RequestMapping("/access/logout1")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }

    @RequestMapping("/access/logout2")
    public ResponseEntity<?> logout1() {
        return customerService.getDeviceListSpark();
    }

}
