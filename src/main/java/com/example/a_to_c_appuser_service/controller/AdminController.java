package com.example.a_to_c_appuser_service.controller;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.service.AdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("api/admin")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
@Validated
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
    @GetMapping("/access/fetch/farmer/pending/account")
    public ResponseEntity<ApiResponse<?>>fetchAllFarmerAccount(@Valid @NotNull(message = "status can't be null") @NotEmpty(message = "status can't be empty") @RequestParam(value = "status") String status){
        return adminService.fetchAllFarmerAccount(status);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/access/delete/farmer/account")
    public ResponseEntity<ApiResponse<?>>deleteFarmerAccount(@Valid @NotNull(message = "farmerId can't be null") @RequestParam(value = "farmerId") Long farmerId){
        return adminService.deleteFarmerAccount(farmerId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/access/approve/farmer/pending/account")
    public ResponseEntity<ApiResponse<?>>approveFarmerAccount(@Valid @NotNull(message = "reason can't be null") @NotEmpty(message = "reason can't be empty") @RequestParam(value = "reason") String reason,@NotNull(message = "status can't be null") @NotEmpty(message = "status can't be empty") @RequestParam(value = "status") String status,@NotNull(message = "farmerId can't be null") @RequestParam(value = "farmerId") Long farmerId) throws TesseractException, IOException {
        return adminService.approveFarmerAccount(reason,status,farmerId);
    }
//    @PreAuthorize("hasAuthority('ADMIN')")
//    @GetMapping("/access/verify/farmer/account")
//    public ResponseEntity<ApiResponse<?>>verifyFarmerAccount(@Valid @RequestBody AdminDto adminPayload){
//        return adminService.verifyFarmerAccount(adminPayload);
//    }


//    @PreAuthorize("hasAuthority('ADMIN')")
//    @PostMapping("/signup")
//    public ResponseEntity<ApiResponse<?>>app(@Valid @RequestBody AdminDto adminPayload){
//        return adminService.addAdmin(adminPayload);
//    }
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/access/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }
}
