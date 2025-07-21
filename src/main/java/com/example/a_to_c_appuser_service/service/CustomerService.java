package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.CustomerDto;
import org.springframework.http.ResponseEntity;

public interface CustomerService {

    ResponseEntity<ApiResponse<?>> customerSignUp(CustomerDto userDto);

    ResponseEntity<ApiResponse<?>> customerLogin(LoginDto loginDto);

    ResponseEntity<?> getDeviceListSpark();
}
