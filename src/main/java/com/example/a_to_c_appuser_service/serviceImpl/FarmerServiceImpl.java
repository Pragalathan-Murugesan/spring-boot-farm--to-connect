package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.*;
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
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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

        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, farmerPayload.getRole());

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, farmerPayload.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + farmerPayload.getRole());
        }
        if (!farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerPayload.getEmailId())) {
            logger.info(ErrorResponseConstants.FARMER_ALREADY_EXISTS, farmerPayload.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_ALREADY_EXISTS);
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
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorResponseConstants.INCORRECT_PASSWORD_WITH_FARMER);
        }

        String token = jwtUtil.generateToken(user.getEmailId(), user.getRole());
        long expiryTimestampSeconds = (System.currentTimeMillis() + (expirationTime * 1000)) / 1000;
        String farmerResponseDto = toFarmerStatusResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager,loginDto.getEmailId()));

        Map<String, Object> userInfo = Map.of(
                SuccessResponseConstants.LASTNAME, user.getLastName(),
                SuccessResponseConstants.FARMER_STATUS, farmerResponseDto,
                SuccessResponseConstants.EMAIL_ID, user.getEmailId(),
                SuccessResponseConstants.TOKEN, token,
                SuccessResponseConstants.EXPIRED_TIME, expiryTimestampSeconds
        );

        logger.info(SuccessResponseConstants.LOGIN_SUCCESS_WITH_FARMER, loginDto.getEmailId());
        return ResponseEntity.ok(new ApiResponse<>(SuccessResponseConstants.LOGIN_SUCCESS_WITH_FARMER, userInfo));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> addProduct(ProductDto productPayload) throws IOException {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!farmerCriteriaBuilderMethods.isProductAvailable(entityManager, productPayload.getName())) {
            logger.info(ErrorResponseConstants.PRODUCT_ALREADY_EXISTS, productPayload.getName());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.PRODUCT_ALREADY_EXISTS);
        }

        String productImage = fileUploadService.uploadFile(productPayload.getImageUrl(), productPayload.getName());

       Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager,AuthUtils.getCurrentUserEmail());
        Product createProduct = new Product();
        createProduct.setName(productPayload.getName());
        createProduct.setFarmer(farmer);
        createProduct.setDescription(productPayload.getDescription());
        createProduct.setCategory(productPayload.getCategory());
        createProduct.setPrice(productPayload.getPrice());
        createProduct.setQuantity(productPayload.getQuantity());
        createProduct.setImageUrl(productImage);
        createProduct.setIsActive(true);
        createProduct.setCreatedAt(System.currentTimeMillis());
        productRepo.save(createProduct);
        logger.info(SuccessResponseConstants.FARMER_ADD_SUCCESS, EMPTY_LIST);
        return buildSuccessResponse(HttpStatus.CREATED,SuccessResponseConstants.FARMER_ADD_SUCCESS);
    }
    @Override
    public ResponseEntity<ApiResponse<?>> updateProduct(ProductUpdateDto productUpdatePayload) throws IOException {

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!farmerCriteriaBuilderMethods.isProductAvailable(entityManager, productUpdatePayload.getName())) {
            logger.info(ErrorResponseConstants.PRODUCT_ALREADY_EXISTS, productUpdatePayload.getName());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.PRODUCT_ALREADY_EXISTS);
        }

        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, AuthUtils.getCurrentUserEmail());
        Product product = farmerCriteriaBuilderMethods.getProductByProductId(entityManager, productUpdatePayload.getId());
        if (product==null){
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        setIfPresent(productUpdatePayload.getName(), name -> product.setName(name));
        setIfPresent(productUpdatePayload.getDescription(), product::setDescription);
        setIfPresent(productUpdatePayload.getCategory(), product::setCategory);
        setIfPresent(productUpdatePayload.getPrice(), product::setPrice);
        setIfPresent(productUpdatePayload.getQuantity(), product::setQuantity);
        MultipartFile imageFile = productUpdatePayload.getImageUrl();

        if (imageFile != null && !imageFile.isEmpty()) {
            String uploadedImage = fileUploadService.uploadFile(imageFile, productUpdatePayload.getName());
            product.setImageUrl(uploadedImage);
        }

        product.setFarmer(farmer);
        product.setIsActive(true);
        product.setUpdateAt(System.currentTimeMillis());
        productRepo.save(product);
        logger.info(SuccessResponseConstants.FARMER_UPDATED_SUCCESS, EMPTY_LIST);
        return buildSuccessResponse(HttpStatus.OK,SuccessResponseConstants.FARMER_UPDATED_SUCCESS);    }

    @Override
    public ResponseEntity<ApiResponse<?>> updateFarmer(UpdateFarmerDto updateFarmerDto) {
        return null;
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchFarmer(String farmerEmailId) {
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerEmailId)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, farmerEmailId);
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }
        FarmerResponseDto farmerResponseDto = toFarmerResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager,farmerEmailId));
        if (farmerResponseDto==null){
            logger.error(ErrorResponseConstants.FARMER_PROFILE_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.FARMER_PROFILE_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS, farmerResponseDto));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchFarmerStatus(String farmerEmailId) {
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerEmailId)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, farmerEmailId);
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }
        Object farmerResponseDto = toFarmerStatusResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager,farmerEmailId));
        logger.info(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS, farmerResponseDto));
    }

    private String toFarmerStatusResponseDto(Farmer farmerByEmail) {
        return farmerByEmail.getStatus();
    }


    @Override
    public ResponseEntity<ApiResponse<?>> fetchAllProduct(String farmerEmailId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, AuthUtils.getCurrentUserEmail())) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }

       List<ProductResponseDto> farmerProducts = getFarmerProducts(farmerEmailId);
        if (farmerProducts.isEmpty()){
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.FARMER_ALL_PRODUCTS_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_ALL_PRODUCTS_FETCHED_SUCCESS, farmerProducts));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchProductById(Long productId) {
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, AuthUtils.getCurrentUserEmail())) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }

        ProductResponseDto farmerProducts = toProductResponseDto(farmerCriteriaBuilderMethods.getProductByProductId(entityManager,productId));
        if (farmerProducts==null){
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND,ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.FARMER_PRODUCT_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_PRODUCT_FETCHED_SUCCESS, farmerProducts));
    }

    private <T> void setIfPresent(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));
    }

    public List<ProductResponseDto> getFarmerProducts(String farmerEmailId) {
        return farmerCriteriaBuilderMethods
                .getProductsByFarmerEmailOrId(entityManager, farmerEmailId, null)
                .stream()
                .map(this::toProductResponseDto)
                .toList();
    }


    public ProductResponseDto toProductResponseDto(Product product) {
        Farmer farmer = product.getFarmer();
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setCategory(product.getCategory());
        dto.setImageUrl(product.getImageUrl());
        dto.setIsActive(product.getIsActive());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdateAt(product.getUpdateAt());

        if (farmer != null) {
            dto.setFarmerName(farmer.getFirstName() + " " + farmer.getLastName());
            dto.setFarmerEmail(farmer.getEmailId());
        }

        return dto;
    }
public FarmerResponseDto toFarmerResponseDto(Farmer farmer) {
    FarmerResponseDto dto = new FarmerResponseDto();
    dto.setId(farmer.getId());
    dto.setFirstName(farmer.getFirstName());
    dto.setLastName(farmer.getLastName());
    dto.setEmailId(farmer.getEmailId());
    dto.setMobileNumber(farmer.getMobileNumber());
    dto.setAge(farmer.getAge());
    dto.setPattaOrChittaImageUrl(farmer.getPattaOrChittaImageUrl());
    dto.setGeoStromFarmingLandImageUrl(farmer.getGeoStromFarmingLandImageUrl());
    dto.setStatus(farmer.getStatus());
    dto.setRole(farmer.getRole());
    dto.setAddressProofImageUrl(farmer.getAddressProofImageUrl());

    return dto;
}

}
