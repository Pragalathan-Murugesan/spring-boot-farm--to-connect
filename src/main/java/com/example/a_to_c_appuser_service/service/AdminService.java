package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import org.springframework.http.ResponseEntity;

public interface AdminService {

    ResponseEntity<ApiResponse<?>> adminLogin(LoginDto loginDto);

    ResponseEntity<ApiResponse<?>> addAdmin(AdminDto adminPayload);
}
