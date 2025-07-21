package com.example.a_to_c_appuser_service.controller;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> loginAdmin(@Valid @RequestBody LoginDto loginDto){
        return adminService.adminLogin(loginDto);
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> addAdmin(@Valid @RequestBody AdminDto adminPayload){
        return adminService.addAdmin(adminPayload);
    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @RequestMapping("/access/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }
}
