package com.example.a_to_c_appuser_service.service;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

public interface AdminService {

    ResponseEntity<ApiResponse<?>> adminLogin(LoginDto loginDto);

    ResponseEntity<ApiResponse<?>> addAdmin(AdminDto adminPayload);

    ResponseEntity<ApiResponse<?>> fetchAllFarmerAccount(String status);

    ResponseEntity<ApiResponse<?>> approveFarmerAccount(String reason,String status,Long farmerId) throws TesseractException, IOException;
    ResponseEntity<ApiResponse<?>> deleteFarmerAccount(Long farmerId);

}
