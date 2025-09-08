package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.config.S3Config;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.AdminDto;
import com.example.a_to_c_appuser_service.dto.FarmerResponseDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.ProductResponseDto;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.*;
import com.example.a_to_c_appuser_service.service.AdminService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.FarmerCriteriaBuilderMethods;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.AuthUtils;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;
    private final AdminRepo adminRepo;
    private final FarmerRepo farmerRepo;
    private final FarmerApprovalRepo farmerApprovalRepo;
    private final UserDetailsCriteriaBuildersMethods criteriaBuildersMethods;
    private final RoleMappingRepo roleMappingRepo;
    private final AppUserRepo appUserRepo;
    private final UserDetailsCriteriaBuildersMethods userDetailsCriteriaBuildersMethods;
    private final EntityManager entityManager;
    private final FarmerCriteriaBuilderMethods farmerCriteriaBuilderMethods;
    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;
    @Value("${minio.bucket}")
    private String bucketName;
    private final S3Config s3Config;


    @Override
    public ResponseEntity<ApiResponse<?>> adminLogin(LoginDto loginDto) {

        AppUser user = criteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId(),loginDto.getRole());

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
    public ResponseEntity<ApiResponse<?>> addAdmin(AdminDto adminPayload) {
        RoleMaster roleMaster = criteriaBuildersMethods.getByRole(entityManager, adminPayload.getRole());
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, adminPayload.getRole());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse<>(ErrorResponseConstants.INVALID_ROLE, adminPayload.getRole()));
        }
        if (!criteriaBuildersMethods.isAdminEmailAvailable(entityManager, adminPayload.getEmailId())) {
            logger.info(ErrorResponseConstants.ADMIN_ALREADY_EXISTS);
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(ErrorResponseConstants.ADMIN_ALREADY_EXISTS, EMPTY_LIST));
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

    @Override
    public ResponseEntity<ApiResponse<?>> fetchAllFarmerAccount(String status) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        List<FarmerResponseDto> farmerList = getFarmerProducts(status);
        if (farmerList.isEmpty()) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.FETCH_ALL_PENDING_FARMER);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FETCH_ALL_PENDING_FARMER, farmerList));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> approveFarmerAccount(String reason, String status, Long farmerId) throws TesseractException, IOException {
        String role = AuthUtils.getCurrentUserRole();
        String adminEmailId = AuthUtils.getCurrentUserEmail();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        Admin admin = userDetailsCriteriaBuildersMethods.fetchAdmin(entityManager,adminEmailId);
        if (admin==null){
            logger.error(ErrorResponseConstants.ADMIN_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.ADMIN_NOT_AVAILABLE);
        }
        Farmer farmer = farmerCriteriaBuilderMethods.fetchFarmerById(entityManager, farmerId);
        if (farmer==null){
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }
        FarmerApproval existingFarmerApproval = farmerCriteriaBuilderMethods.fetchApprovalByFarmerId(entityManager,farmerId);
        long createAtTime = System.currentTimeMillis();

        if (existingFarmerApproval!=null) {
            existingFarmerApproval.setAdmin(admin);
            existingFarmerApproval.setFarmer(farmer);
            existingFarmerApproval.setReason(reason);
            existingFarmerApproval.setStatus(status);
            existingFarmerApproval.setCreatedAt(createAtTime);
            farmerApprovalRepo.save(existingFarmerApproval);
        }else {
            FarmerApproval farmerApproval = new FarmerApproval();
            farmerApproval.setAdmin(admin);
            farmerApproval.setFarmer(farmer);
            farmerApproval.setReason(reason);
            farmerApproval.setStatus(status);
            farmerApproval.setCreatedAt(createAtTime);
            farmerApprovalRepo.save(farmerApproval);
        }
        farmer.setStatus(status);
        farmer.setUpdateAt(createAtTime);
        farmerRepo.save(farmer);
        logger.info(SuccessResponseConstants.FARMER_APPROVED);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_APPROVED,EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> deleteFarmerAccount(Long farmerId) {
        String role = AuthUtils.getCurrentUserRole();
        String adminEmailId = AuthUtils.getCurrentUserEmail();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        Admin admin = userDetailsCriteriaBuildersMethods.fetchAdmin(entityManager,adminEmailId);
        if (admin==null){
            logger.error(ErrorResponseConstants.ADMIN_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.ADMIN_NOT_AVAILABLE);
        }
        AppUser appUser = userDetailsCriteriaBuildersMethods.fetchAppUserById(entityManager,farmerId);
        FarmerApproval farmerApproval = farmerCriteriaBuilderMethods.fetchApprovalByFarmerId(entityManager,farmerId);
        Farmer farmer = farmerCriteriaBuilderMethods.fetchFarmerById(entityManager, farmerId);
        RoleMapping roleMapping = farmerCriteriaBuilderMethods.fetchFarmerId(entityManager, farmerId);

        if (appUser==null && farmerApproval==null && farmer==null){
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }else {
        appUserRepo.delete(appUser);
        farmerApprovalRepo.delete(farmerApproval);
        roleMappingRepo.delete(roleMapping);
        farmerRepo.delete(farmer);
        }
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_DELETED,EMPTY_LIST));

    }

    public List<FarmerResponseDto> getFarmerProducts(String status) {
        return farmerCriteriaBuilderMethods
                .fetchPendingFarmers(entityManager,status)
                .stream()
                .map(this::toProductResponseDto)
                .toList();
    }

    public FarmerResponseDto toProductResponseDto(Farmer farmer) {
        FarmerResponseDto farmerResponseDto = new FarmerResponseDto();
        if (!farmer.getStatus().equals(SuccessResponseConstants.PENDING_STATUS)) {
            FarmerApproval existingFarmerApproval = farmerCriteriaBuilderMethods.fetchApprovalByFarmerId(entityManager, farmer.getId());
            farmerResponseDto.setReason(existingFarmerApproval.getReason());
        }
        farmerResponseDto.setId(farmer.getId());
        farmerResponseDto.setFirstName(farmer.getFirstName());
        farmerResponseDto.setLastName(farmer.getLastName());
        farmerResponseDto.setCreatedAt(farmer.getCreatedAt());
        farmerResponseDto.setEmailId(farmer.getEmailId());
        farmerResponseDto.setMobileNumber(farmer.getMobileNumber());
        farmerResponseDto.setAge(farmer.getAge());
        farmerResponseDto.setRole(farmer.getRole());
        farmerResponseDto.setReason("None");
        farmerResponseDto.setFarmerType(farmer.getFarmerType());
        farmerResponseDto.setPattaOrChittaImageUrl(farmer.getPattaOrChittaImageUrl());
        farmerResponseDto.setAddressProofImageUrl(farmer.getAddressProofImageUrl());
        farmerResponseDto.setGeoStromFarmingLandImageUrl(farmer.getGeoStromFarmingLandImageUrl());
        farmerResponseDto.setStatus(farmer.getStatus());

        return farmerResponseDto;
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }
    public File downloadImageFromMinio(String key) throws IOException, IOException {
        File tempFile = File.createTempFile("ocr-", ".png");

        s3Config.s3Client().getObject(
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build(),
                tempFile.toPath()
        );

        return tempFile;
    }
    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));

    }
}
