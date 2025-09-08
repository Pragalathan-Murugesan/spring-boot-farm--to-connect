package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.DeliveryBoyDto;
import com.example.a_to_c_appuser_service.dto.ForgotPasswordDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.*;
import com.example.a_to_c_appuser_service.service.DeliveryBoyService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.DeliveryBoyCriteriaBuilderMethods;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.FarmerCriteriaBuilderMethods;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.AuthUtils;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DeliveryBoyServiceImpl implements DeliveryBoyService {

    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final JavaMailSender mailSender;
    private final EntityManager entityManager;
    private final UserDetailsCriteriaBuildersMethods userDetailsCriteriaBuildersMethods;
    private final FarmerCriteriaBuilderMethods farmerCriteriaBuilderMethods;
    private final OrdersRepo ordersRepo;
    private final ProductRepo productRepo;
    private final DeliveryBoyCriteriaBuilderMethods deliveryBoyCriteriaBuilderMethods;
    private final FileUploadService fileUploadService;
    private final RoleMappingRepo roleMappingRepo;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final DeliveryBoyRepo deliveryBoyRepo;
    private final DeliveryBoyProfileRepo deliveryBoyProfileRepo;
    private final JwtUtil jwtUtil;
    Logger logger = LoggerFactory.getLogger(DeliveryBoyServiceImpl.class);
    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;
    @Value(("${mail.username"))
    private String fromMail;

    @Override
    public ResponseEntity<ApiResponse<?>> deliveryBoySignUp(DeliveryBoyDto deliveryBoyDto) throws IOException {

        if (!userDetailsCriteriaBuildersMethods.isUserEmailAvailable(entityManager, deliveryBoyDto.getEmailId(), deliveryBoyDto.getRole())) {
            logger.info(ErrorResponseConstants.USER_ALREADY_EXISTS, deliveryBoyDto.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.USER_ALREADY_EXISTS);
        }

        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, deliveryBoyDto.getRole());
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, deliveryBoyDto.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + deliveryBoyDto.getRole());
        }
        if (!SuccessResponseConstants.DELIVERY_BOY.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, deliveryBoyDto.getEmailId());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        String licenceUrl = fileUploadService.uploadFile(deliveryBoyDto.getLicenceImge(), deliveryBoyDto.getFirstName());

        DeliveryBoyProfile deliveryBoyProfile = new DeliveryBoyProfile();
        deliveryBoyProfile.setFirstName(deliveryBoyDto.getFirstName());
        deliveryBoyProfile.setLastName(deliveryBoyDto.getLastName());
        deliveryBoyProfile.setEmailId(deliveryBoyDto.getEmailId());
        deliveryBoyProfile.setPassword(bCryptPasswordEncoder.encode(deliveryBoyDto.getPassword()));
        deliveryBoyProfile.setMobileNumber(deliveryBoyDto.getMobileNumber());
        deliveryBoyProfile.setAge(deliveryBoyDto.getAge());
        deliveryBoyProfile.setRole(deliveryBoyDto.getRole());
        deliveryBoyProfile.setLicenceImge(licenceUrl);
        deliveryBoyProfile.setAddress(deliveryBoyDto.getAddress());
        deliveryBoyProfile.setCreateAt(System.currentTimeMillis());

        deliveryBoyProfileRepo.save(deliveryBoyProfile);

        RoleMapping roleMapping = new RoleMapping();
        roleMapping.setUser(deliveryBoyProfile);
        roleMapping.setRoleMaster(roleMaster);
        roleMapping.setCreatedAt(System.currentTimeMillis());

        roleMappingRepo.save(roleMapping);

        logger.info(SuccessResponseConstants.SIGN_UP_SUCCESS, deliveryBoyProfile.getEmailId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(SuccessResponseConstants.SIGN_UP_SUCCESS, EMPTY_LIST));
    }


    @Override
    public ResponseEntity<ApiResponse<?>> deliveryBoyLogin(LoginDto loginDto) {
        AppUser user = userDetailsCriteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId(), loginDto.getRole());

        if (user == null) {
            logger.warn(ErrorResponseConstants.LOGIN_FAILED, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.LOGIN_FAILED);
        }

        if (!user.getRole().equals(loginDto.getRole())) {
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
    public ResponseEntity<?> sendForgotPasswordOtp(String farmerEmailId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        String otp = String.format("%06d", new Random().nextInt(999999));

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.DELIVERY_BOY.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        DeliveryBoyProfile deliveryBoyProfile = deliveryBoyCriteriaBuilderMethods.fetchDeliveryBoyByEmail(entityManager, farmerEmailId);

        if (deliveryBoyProfile == null) {
            logger.error(ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
        }
        deliveryBoyProfile.setOtp(otp);
        deliveryBoyProfile.setOtp(bCryptPasswordEncoder.encode(otp));
        deliveryBoyProfile.setOtpExpiry(LocalDateTime.now().plusMinutes(2));
        deliveryBoyProfile.setOtpAttempts(0);
        deliveryBoyProfile.setUpdateAt(System.currentTimeMillis());
        deliveryBoyProfileRepo.save(deliveryBoyProfile);
        sendOtpEmail(fromMail, farmerEmailId, otp);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_OTP_SUCCESS, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> verifyOTP(String farmerEmailId, String otp) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.DELIVERY_BOY.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        DeliveryBoyProfile deliveryBoyProfile = deliveryBoyCriteriaBuilderMethods.fetchDeliveryBoyByEmail(entityManager, farmerEmailId);
        if (deliveryBoyProfile == null) {
            logger.error(ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
        }
        if (deliveryBoyProfile.getOtpExpiry() == null || deliveryBoyProfile.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.OTP_EXPIRED, EMPTY_LIST));
        }
        if (deliveryBoyProfile.getOtpAttempts() >= 5) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.TOO_MANY_ATTEMPTS, EMPTY_LIST));
        }

        // Verify OTP
        if (!bCryptPasswordEncoder.matches(otp, deliveryBoyProfile.getOtp())) {
            deliveryBoyProfile.setOtpAttempts(deliveryBoyProfile.getOtpAttempts() + 1);
            deliveryBoyProfileRepo.save(deliveryBoyProfile);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.INVALID_OTP, EMPTY_LIST));
        }

        deliveryBoyProfile.setUpdateAt(System.currentTimeMillis());
        deliveryBoyProfile.setOtp(null);
        deliveryBoyProfile.setOtpExpiry(null);
        deliveryBoyProfile.setOtpAttempts(0);
        deliveryBoyProfileRepo.save(deliveryBoyProfile);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.OTP_VERIFIED, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<?> forgotPassword(ForgotPasswordDto forgotPasswordDto) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.DELIVERY_BOY.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        DeliveryBoyProfile deliveryBoyProfile = deliveryBoyCriteriaBuilderMethods.fetchDeliveryBoyByEmail(entityManager, forgotPasswordDto.getEmailId());
        if (deliveryBoyProfile == null) {
            logger.error(ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.DELIVERY_BOY_NOT_AVAILABLE);
        }

        if (Objects.equals(forgotPasswordDto.getNewPassword(), forgotPasswordDto.getConfirmPassword())) {
            deliveryBoyProfile.setPassword(bCryptPasswordEncoder.encode(forgotPasswordDto.getConfirmPassword()));
            deliveryBoyProfile.setUpdateAt(System.currentTimeMillis());
            deliveryBoyProfileRepo.save(deliveryBoyProfile);
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.DELIVERY_BOY_NEW_PASSWORD_UPDATED, EMPTY_LIST));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.DELIVERY_BOY_NEW_PASSWORD_AND_CONFIRM_PASSWORD_NOT_MATCH, EMPTY_LIST));
        }
    }

    @Async
    public void sendOtpEmail(String from, String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Forgot Password OTP");
        message.setText("Your OTP for password reset is: " + otp +
                "\n\nThis OTP is valid for only 2 minutes. Please do not share it with anyone.");
        mailSender.send(message);
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {

        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));

    }
}
