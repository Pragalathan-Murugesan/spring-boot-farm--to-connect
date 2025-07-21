package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.FarmerDto;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.ProductDto;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.FarmerRepo;
import com.example.a_to_c_appuser_service.repo.ProductRepo;
import com.example.a_to_c_appuser_service.repo.RoleMappingRepo;
import com.example.a_to_c_appuser_service.service.FarmerService;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FarmerServiceImpl implements FarmerService {

    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final EntityManager entityManager;
    private final UserDetailsCriteriaBuildersMethods userDetailsCriteriaBuildersMethods;
    private final FarmerCriteriaBuilderMethods farmerCriteriaBuilderMethods;
    private final FarmerRepo farmerRepo;
    private final ProductRepo productRepo;
    private final FileUploadService fileUploadService;
    private final RoleMappingRepo roleMappingRepo;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;
    Logger logger = LoggerFactory.getLogger(FarmerServiceImpl.class);
    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;

    @Override
    public ResponseEntity<ApiResponse<?>> farmerSignUp(FarmerDto farmerPayload) throws IOException {
        if (!farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerPayload.getEmailId())) {
            logger.info(ErrorResponseConstants.FARMER_ALREADY_EXISTS, farmerPayload.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_ALREADY_EXISTS);
        }

        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, farmerPayload.getRole());

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, farmerPayload.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + farmerPayload.getRole());
        }

        String addressProofUrl = fileUploadService.uploadFile(farmerPayload.getAddressProofImageUrl(), farmerPayload.getFirstName());
        String pattaOrChittaUrl = fileUploadService.uploadFile(farmerPayload.getPattaOrChittaImageUrl(), farmerPayload.getFirstName());
        String geoStormUrl = fileUploadService.uploadFile(farmerPayload.getGeoStromFarmingLandImageUrl(), farmerPayload.getFirstName());
        Farmer createFarmer = new Farmer();
        createFarmer.setFirstName(farmerPayload.getFirstName());
        createFarmer.setLastName(farmerPayload.getLastName());
        createFarmer.setEmailId(farmerPayload.getEmailId());
        createFarmer.setPassword(bCryptPasswordEncoder.encode(farmerPayload.getPassword()));
        createFarmer.setMobileNumber(farmerPayload.getMobileNumber());
        createFarmer.setAge(farmerPayload.getAge());
        createFarmer.setRole(roleMaster.getRoleName());
        createFarmer.setAddressProofImageUrl(addressProofUrl);
        createFarmer.setFarmerType(farmerPayload.getFarmerType());
        createFarmer.setPattaOrChittaImageUrl(pattaOrChittaUrl);
        createFarmer.setGeoStromFarmingLandImageUrl(geoStormUrl);
        createFarmer.setCreatedAt(System.currentTimeMillis());
        createFarmer.setStatus(SuccessResponseConstants.PENDING_STATUS);
        farmerRepo.save(createFarmer);

        RoleMapping roleMapping = new RoleMapping();
        roleMapping.setUser(createFarmer);
        roleMapping.setRoleMaster(roleMaster);
        roleMapping.setCreatedAt(System.currentTimeMillis());

        roleMappingRepo.save(roleMapping);

        logger.info(SuccessResponseConstants.FARMER_SIGN_UP_SUCCESS, farmerPayload.getEmailId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(SuccessResponseConstants.FARMER_SIGN_UP_SUCCESS, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> farmerLogin(LoginDto loginDto) {
        AppUser user = userDetailsCriteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId());

        if (user == null) {
            logger.warn(ErrorResponseConstants.LOGIN_FAILED, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.LOGIN_FAILED);
        }

        if (!SuccessResponseConstants.FARMER.equals(user.getRole())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        if (!bCryptPasswordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            logger.warn(ErrorResponseConstants.INCORRECT_PASSWORD_WITH_FARMER, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.BAD_GATEWAY, ErrorResponseConstants.INCORRECT_PASSWORD_WITH_FARMER);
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

        logger.info(SuccessResponseConstants.LOGIN_SUCCESS_WITH_FARMER, loginDto.getEmailId());
        return ResponseEntity.ok(new ApiResponse<>(SuccessResponseConstants.LOGIN_SUCCESS_WITH_FARMER, userInfo));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> addProduct(ProductDto productPayload) throws IOException {

        if (!farmerCriteriaBuilderMethods.isProductAvailable(entityManager, productPayload.getName())) {
            logger.info(ErrorResponseConstants.PRODUCT_ALREADY_EXISTS, productPayload.getName());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.PRODUCT_ALREADY_EXISTS);
        }

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        ///  hello
       Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager,AuthUtils.getCurrentUserEmail());
        Product createProduct = new Product();
        createProduct.setName(productPayload.getName());
        createProduct.setFarmer(farmer);
        createProduct.setDescription(productPayload.getDescription());
        createProduct.setCategory(productPayload.getCategory());
        createProduct.setPrice(productPayload.getPrice());
        createProduct.setQuantity(productPayload.getQuantity());
        createProduct.setImageUrl(String.valueOf(productPayload.getImageUrl()));
        createProduct.setIsActive(true);
        createProduct.setCreatedAt(System.currentTimeMillis());
        productRepo.save(createProduct);
        logger.info(SuccessResponseConstants.FARMER_ADD_SUCCESS, EMPTY_LIST);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(SuccessResponseConstants.FARMER_ADD_SUCCESS, EMPTY_LIST));
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));
    }
}
