package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.AdminRepo;
import com.example.a_to_c_appuser_service.repo.RoleMappingRepo;
import com.example.a_to_c_appuser_service.service.AdminService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;
    private final AdminRepo adminRepo;
    private final UserDetailsCriteriaBuildersMethods criteriaBuildersMethods;
    private final RoleMappingRepo roleMappingRepo;
    private final EntityManager entityManager;
    private Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);
    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;


    @Override
    public ResponseEntity<ApiResponse<?>> adminLogin(LoginDto loginDto) {

        AppUser user = criteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId());

        if (user == null) {
            logger.warn(ErrorResponseConstants.LOGIN_FAILED, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.LOGIN_FAILED);
        }

        if (!SuccessResponseConstants.ADMIN.equals(user.getRole())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        if (!bCryptPasswordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            logger.warn(ErrorResponseConstants.INCORRECT_PASSWORD, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.BAD_GATEWAY, ErrorResponseConstants.INCORRECT_PASSWORD);
        }

        String token = jwtUtil.generateToken(user.getEmailId(), user.getRole());
        long expiryTimestampSeconds = (System.currentTimeMillis() + (expirationTime * 1000)) / 1000;

        Map<String, Object> userInfo = Map.of(
                SuccessResponseConstants.FIRSTNAME, user.getFirstName(),
                SuccessResponseConstants.LASTNAME, user.getLastName(),
                SuccessResponseConstants.EMAIL_ID, user.getEmailId(),
                SuccessResponseConstants.TOKEN, token,
                SuccessResponseConstants.EXPIRED_TIME, expiryTimestampSeconds
        );

        logger.info(SuccessResponseConstants.LOGIN_SUCCESS, loginDto.getEmailId());
        return ResponseEntity.ok(new ApiResponse<>(SuccessResponseConstants.LOGIN_SUCCESS, userInfo));
    }


    @Override
    public ResponseEntity<ApiResponse<?>> addAdmin(AdminDto adminPayload) {
        if (!criteriaBuildersMethods.isAdminEmailAvailable(entityManager, adminPayload.getEmailId())) {
            logger.info(ErrorResponseConstants.ADMIN_ALREADY_EXISTS);
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(ErrorResponseConstants.ADMIN_ALREADY_EXISTS, EMPTY_LIST));
        }

        RoleMaster roleMaster = criteriaBuildersMethods.getByRole(entityManager, adminPayload.getRole());
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, adminPayload.getRole());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse<>(ErrorResponseConstants.INVALID_ROLE, adminPayload.getRole()));
        }

        Admin createAdmin = new Admin();
        createAdmin.setFirstName(adminPayload.getFirstName());
        createAdmin.setLastName(adminPayload.getLastName());
        createAdmin.setEmailId(adminPayload.getEmailId());
        createAdmin.setPassword(bCryptPasswordEncoder.encode(adminPayload.getPassword()));
        createAdmin.setMobileNumber(adminPayload.getMobileNumber());
        createAdmin.setAge(adminPayload.getAge());
        createAdmin.setRole(adminPayload.getRole());
        createAdmin.setCreateAt(System.currentTimeMillis());

        adminRepo.save(createAdmin);

        RoleMapping roleMapping = new RoleMapping();
        roleMapping.setUser(createAdmin);
        roleMapping.setRoleMaster(roleMaster);
        roleMapping.setCreatedAt(System.currentTimeMillis());

        roleMappingRepo.save(roleMapping);
        logger.info(SuccessResponseConstants.SIGN_UP_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(SuccessResponseConstants.SIGN_UP_SUCCESS, EMPTY_LIST));

    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));

    }
}
