package com.example.spring_boot_learning.controller;

import com.example.spring_boot_learning.config.ApiResponse;
import com.example.spring_boot_learning.dto.UserDto;
import com.example.spring_boot_learning.service.UserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserDetailsService userDetailsService;

    @PostMapping("/signup")
    private ResponseEntity<ApiResponse> signUp(@Valid @RequestBody UserDto userDto){
       return userDetailsService.signUp(userDto);
    }

    @PostMapping("/login")
    private ResponseEntity<ApiResponse> login(@RequestParam String emailId, @RequestParam String password){
        return userDetailsService.login(emailId,password);
    }
    @RequestMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }


}
