package com.example.spring_boot_learning.service;

import com.example.spring_boot_learning.config.ApiResponse;
import com.example.spring_boot_learning.dto.LoginDto;
import com.example.spring_boot_learning.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

public interface UserDetailsService {

    ResponseEntity<ApiResponse> signUp(UserDto userDto);

    ResponseEntity<ApiResponse> login(LoginDto loginDto);
}
