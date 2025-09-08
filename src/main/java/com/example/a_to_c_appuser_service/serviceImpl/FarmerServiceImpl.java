package com.example.a_to_c_appuser_service.serviceImpl;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.lang.GeoLocation;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.drew.metadata.exif.GpsDirectory;
import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.*;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.FarmerRepo;
import com.example.a_to_c_appuser_service.repo.OrdersRepo;
import com.example.a_to_c_appuser_service.repo.ProductRepo;
import com.example.a_to_c_appuser_service.repo.RoleMappingRepo;
import com.example.a_to_c_appuser_service.service.FarmerService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.FarmerCriteriaBuilderMethods;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.AuthUtils;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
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
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerServiceImpl implements FarmerService {
    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final JavaMailSender mailSender;
    private final EntityManager entityManager;
    private final UserDetailsCriteriaBuildersMethods userDetailsCriteriaBuildersMethods;
    private final FarmerCriteriaBuilderMethods farmerCriteriaBuilderMethods;
    private final FarmerRepo farmerRepo;
    private final OrdersRepo ordersRepo;
    private final ProductRepo productRepo;
    private final FileUploadService fileUploadService;
    private final RoleMappingRepo roleMappingRepo;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtUtil jwtUtil;
    Logger logger = LoggerFactory.getLogger(FarmerServiceImpl.class);
    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;
    @Value(("${mail.username"))
    private String fromMail;

    public static GeoLocation extractGeoLocation(MultipartFile imageFile) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(imageFile.getInputStream());
            GpsDirectory gpsDirectory = metadata.getFirstDirectoryOfType(GpsDirectory.class);

            if (gpsDirectory != null) {
                GeoLocation geoLocation = gpsDirectory.getGeoLocation();
                System.out.println("✅ Found GPS: Lat=" + geoLocation.getLatitude()
                        + ", Lng=" + geoLocation.getLongitude());
                if (geoLocation != null && !geoLocation.isZero()) {

                    return geoLocation;
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public static double[] extractLatLngFromOCR(MultipartFile file) throws IOException, TesseractException {
        File convFile = File.createTempFile("upload_", ".jpg");
        try (FileOutputStream fos = new FileOutputStream(convFile)) {
            fos.write(file.getBytes());
        }

        BufferedImage bufferedImage = ImageIO.read(convFile);
        if (bufferedImage == null) {
            throw new IOException("Unsupported or corrupted image file");
        }
        File tempImage = File.createTempFile("ocr_", ".png");
        ImageIO.write(bufferedImage, "png", tempImage);

        File tessDataFolder = new File(System.getProperty("java.io.tmpdir"), "tessdata");
        if (!tessDataFolder.exists()) {
            tessDataFolder.mkdirs();
            copyResourceFile("/tessdata/eng.traineddata", new File(tessDataFolder, "eng.traineddata"));
        }

        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataFolder.getAbsolutePath());
        tesseract.setLanguage("eng");
        String text = tesseract.doOCR(tempImage);

        Pattern pattern = Pattern.compile("Lat(?:itude)?[:\\s]*([0-9.]+)[°]?\\s*Long(?:itude)?[:\\s]*([0-9.]+)");
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            double latitude = Double.parseDouble(matcher.group(1));
            double longitude = Double.parseDouble(matcher.group(2));
            return new double[]{latitude, longitude};
        }

        return null;
    }

    private static void copyResourceFile(String resourcePath, File targetFile) throws IOException {
        try (InputStream in = FarmerServiceImpl.class.getResourceAsStream(resourcePath);
             OutputStream out = new FileOutputStream(targetFile)) {
            if (in == null) throw new FileNotFoundException("Resource not found: " + resourcePath);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    private static double[] extractFromMetadata(MultipartFile file)
            throws IOException, ImageProcessingException {

        try (InputStream is = file.getInputStream()) {
            Metadata metadata = ImageMetadataReader.readMetadata(is);

            GpsDirectory gpsDirectory = metadata.getFirstDirectoryOfType(GpsDirectory.class);
            if (gpsDirectory != null) {
                com.drew.lang.GeoLocation geoLocation = gpsDirectory.getGeoLocation();
                if (geoLocation != null) {
                    return new double[]{
                            geoLocation.getLatitude(),
                            geoLocation.getLongitude()
                    };
                }
            }
        }
        return null;
    }

    private static double[] extractFromOCR(MultipartFile file)
            throws IOException, TesseractException {
        // Your OCR implementation here (as backup)
        // Make sure to handle Tesseract data properly
        return null;
    }

    // Helper method to copy resource folder to filesystem
    private static void copyResourceFolder(String resourcePath, File dest) throws IOException {
        String[] resources = new File(FarmerServiceImpl.class.getResource(resourcePath).getFile()).list();
        if (resources != null) {
            for (String fileName : resources) {
                try (InputStream is = FarmerServiceImpl.class.getResourceAsStream(resourcePath + "/" + fileName)) {
                    File outFile = new File(dest, fileName);
                    try (OutputStream os = new FileOutputStream(outFile)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = is.read(buffer)) != -1) {
                            os.write(buffer, 0, bytesRead);
                        }
                    }
                }
            }
        }
    }

    @Override
    public ResponseEntity<ApiResponse<?>> farmerSignUp(FarmerDto farmerPayload) throws IOException, TesseractException, ImageProcessingException {

        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, farmerPayload.getRole());

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, farmerPayload.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + farmerPayload.getRole());
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, farmerPayload.getEmailId());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (!farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerPayload.getEmailId(), farmerPayload.getRole())) {
            logger.info(ErrorResponseConstants.FARMER_ALREADY_EXISTS, farmerPayload.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_ALREADY_EXISTS);
        }
        double[] location = extractLatLngFromOCR(farmerPayload.getGeoStromFarmingLandImageUrl());
        if (location != null && location.length > 0) {
            String addressProofUrl = fileUploadService.uploadFile(farmerPayload.getAddressProofImageUrl(), farmerPayload.getFirstName());
            String pattaOrChittaUrl = fileUploadService.uploadFile(farmerPayload.getPattaOrChittaImageUrl(), farmerPayload.getFirstName());
            String geoStormUrl = fileUploadService.uploadFile(farmerPayload.getGeoStromFarmingLandImageUrl(), farmerPayload.getFirstName());
            Farmer createFarmer = new Farmer();
            createFarmer.setFirstName(farmerPayload.getFirstName());
            createFarmer.setLastName(farmerPayload.getLastName());
            createFarmer.setLat(location[0]);
            createFarmer.setLng(location[1]);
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
        } else {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, ErrorResponseConstants.REQUIRED_GEO_TAGGING_IMAGE);
        }
    }

    @Override
    public ResponseEntity<ApiResponse<?>> farmerLogin(LoginDto loginDto) {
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
            logger.warn(ErrorResponseConstants.INCORRECT_PASSWORD_WITH_FARMER, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorResponseConstants.INCORRECT_PASSWORD_WITH_FARMER);
        }

        String token = jwtUtil.generateToken(user.getEmailId(), user.getRole());
        long expiryTimestampSeconds = (System.currentTimeMillis() + (expirationTime * 1000)) / 1000;
        String farmerResponseDto = toFarmerStatusResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, loginDto.getEmailId()));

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
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (!farmerCriteriaBuilderMethods.isProductAvailable(entityManager, productPayload.getName())) {
            logger.info(ErrorResponseConstants.PRODUCT_ALREADY_EXISTS, productPayload.getName());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.PRODUCT_ALREADY_EXISTS);
        }

        String productImage = fileUploadService.uploadFile(productPayload.getImageUrl(), productPayload.getName());

        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, AuthUtils.getCurrentUserEmail());
        Product createProduct = new Product();
        createProduct.setName(productPayload.getName());
        createProduct.setFarmer(farmer);
        createProduct.setSoldCount(0L);
        createProduct.setLat(farmer.getLat());
        createProduct.setWeight(productPayload.getWeight());
        createProduct.setLng(farmer.getLng());
        createProduct.setDescription(productPayload.getDescription());
        createProduct.setCategory(productPayload.getCategory());
        createProduct.setPrice(productPayload.getPrice());
        createProduct.setQuantity(productPayload.getQuantity());
        createProduct.setImageUrl(productImage);
        createProduct.setIsActive(true);
        createProduct.setCreatedAt(System.currentTimeMillis());
        productRepo.save(createProduct);
        logger.info(SuccessResponseConstants.FARMER_ADD_SUCCESS, EMPTY_LIST);
        return buildSuccessResponse(HttpStatus.CREATED, SuccessResponseConstants.FARMER_ADD_SUCCESS);
    }

    @Override
    public ResponseEntity<ApiResponse<?>> updateProduct(ProductUpdateDto productUpdatePayload) throws IOException {

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (!farmerCriteriaBuilderMethods.isProductAvailable(entityManager, productUpdatePayload.getName())) {
            logger.info(ErrorResponseConstants.PRODUCT_ALREADY_EXISTS, productUpdatePayload.getName());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.PRODUCT_ALREADY_EXISTS);
        }

        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, AuthUtils.getCurrentUserEmail());
        Product product = farmerCriteriaBuilderMethods.getProductByProductId(entityManager, productUpdatePayload.getId());
        if (product == null) {
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        setIfPresent(productUpdatePayload.getName(), name -> product.setName(name));
        setIfPresent(productUpdatePayload.getDescription(), product::setDescription);
        setIfPresent(productUpdatePayload.getCategory(), product::setCategory);
        setIfPresent(productUpdatePayload.getWeight(), product::setWeight);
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
        return buildSuccessResponse(HttpStatus.OK, SuccessResponseConstants.FARMER_UPDATED_SUCCESS);
    }

    @Override
    public ResponseEntity<ApiResponse<?>> updateFarmer(UpdateFarmerDto updateFarmerDto) throws IOException {

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Farmer alreadyTakenMobile = farmerCriteriaBuilderMethods.checkIfMobileNumberAlreadyExists(entityManager, updateFarmerDto.getMobileNumber());
        if (alreadyTakenMobile != null) {
            logger.error(ErrorResponseConstants.FARMER_MOBILE_NUMBER_ALREADY_TAKEN);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_MOBILE_NUMBER_ALREADY_TAKEN);
        }

        Farmer updateFarmer = farmerCriteriaBuilderMethods.fetchFarmerById(entityManager, updateFarmerDto.getId());
        if (updateFarmer == null) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }

        String addressProofUrl = fileUploadService.uploadFile(updateFarmerDto.getAddressProofImageUrl(), updateFarmer.getFirstName());
        String pattaOrChittaUrl = fileUploadService.uploadFile(updateFarmerDto.getPattaOrChittaImageUrl(), updateFarmer.getFirstName());
        String geoStormUrl = fileUploadService.uploadFile(updateFarmerDto.getGeoStromFarmingLandImageUrl(), updateFarmer.getFirstName());

        updateFarmer.setMobileNumber(updateFarmerDto.getMobileNumber());
        updateFarmer.setAge(updateFarmerDto.getAge());
        updateFarmer.setAddressProofImageUrl(addressProofUrl);
        updateFarmer.setPattaOrChittaImageUrl(pattaOrChittaUrl);
        updateFarmer.setGeoStromFarmingLandImageUrl(geoStormUrl);
        updateFarmer.setUpdateAt(System.currentTimeMillis());
        farmerRepo.save(updateFarmer);

        logger.info(SuccessResponseConstants.FARMER_UPDATE_SUCCESS, updateFarmer.getEmailId());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse<>(SuccessResponseConstants.FARMER_UPDATE_SUCCESS, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchFarmer(String farmerEmailId) {

        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerEmailId, role)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, farmerEmailId);
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }
        FarmerResponseDto farmerResponseDto = toFarmerResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, farmerEmailId));
        if (farmerResponseDto == null) {
            logger.error(ErrorResponseConstants.FARMER_PROFILE_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_PROFILE_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_PROFILE_FETCHED_SUCCESS, farmerResponseDto));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchFarmerStatus(String farmerEmailId, String role) {
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, farmerEmailId, role)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, farmerEmailId);
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }

        Object farmerResponseDto = toFarmerStatusResponseDto(farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, farmerEmailId));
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
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, AuthUtils.getCurrentUserEmail(), role)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }

        List<ProductResponseDto> farmerProducts = getFarmerProducts(farmerEmailId);
        if (farmerProducts.isEmpty()) {
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.ALL_PRODUCTS_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.ALL_PRODUCTS_FETCHED_SUCCESS, farmerProducts));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> deleteProduct(Long productId, Long farmerId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, AuthUtils.getCurrentUserEmail(), role)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.BAD_REQUEST, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }
      Product product =  farmerCriteriaBuilderMethods.getProductByProductAndFarmerId(entityManager,productId,farmerId);
        if (product==null) {
            logger.info(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.BAD_REQUEST, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        productRepo.delete(product);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.PRODUCT_DELETED_SUCCESSFULLY, EMPTY_LIST));

    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchOrders(Long farmerId, String orderStatus) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        List<Orders> orders = farmerCriteriaBuilderMethods.fetchProcessingOrdersWithItems(entityManager, farmerId, orderStatus);
        if (orders.isEmpty()) {
            logger.error(ErrorResponseConstants.ORDERS_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.ORDERS_NOT_AVAILABLE);
        }
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FETCH_ORDERS, orderItemResponseDto(orders, farmerId)));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> updateOrderStatus(Long orderId, String orderStatus) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        Orders orders = farmerCriteriaBuilderMethods.fetchOrder(entityManager, orderId);
        if (orders == null) {
            logger.warn(ErrorResponseConstants.ORDER_NOT_FOUND, role);
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.ORDER_NOT_FOUND);
        }
        orders.setOrderStatus(orderStatus);
        orders.setUpdatedAt(System.currentTimeMillis());
        ordersRepo.save(orders);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.ORDER_STATUS_UPDATE, EMPTY_LIST));

    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchProductById(Long productId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        if (farmerCriteriaBuilderMethods.isFarmerEmailAvailable(entityManager, AuthUtils.getCurrentUserEmail(), role)) {
            logger.info(ErrorResponseConstants.FARMER_NOT_EXISTS, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_EXISTS);
        }


        ProductResponseDto farmerProducts = toProductResponseDto(farmerCriteriaBuilderMethods.getProductByProductId(entityManager, productId));
        if (farmerProducts == null) {
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.PRODUCT_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.PRODUCT_FETCHED_SUCCESS, farmerProducts));
    }

    private <T> void setIfPresent(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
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
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, farmerEmailId);
        if (farmer == null) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }
        farmer.setOtp(otp);
        farmer.setOtp(bCryptPasswordEncoder.encode(otp));
        farmer.setOtpExpiry(LocalDateTime.now().plusMinutes(2));
        farmer.setOtpAttempts(0);
        farmer.setUpdateAt(System.currentTimeMillis());
        farmerRepo.save(farmer);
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
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, farmerEmailId);
        if (farmer == null) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }
        if (farmer.getOtpExpiry() == null || farmer.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.OTP_EXPIRED, EMPTY_LIST));
        }
        if (farmer.getOtpAttempts() >= 5) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.TOO_MANY_ATTEMPTS, EMPTY_LIST));
        }

        // Verify OTP
        if (!bCryptPasswordEncoder.matches(otp, farmer.getOtp())) {
            farmer.setOtpAttempts(farmer.getOtpAttempts() + 1);
            farmerRepo.save(farmer);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.INVALID_OTP, EMPTY_LIST));
        }

        farmer.setUpdateAt(System.currentTimeMillis());
        farmer.setOtp(null);
        farmer.setOtpExpiry(null);
        farmer.setOtpAttempts(0);
        farmerRepo.save(farmer);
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
        if (!SuccessResponseConstants.FARMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Farmer farmer = farmerCriteriaBuilderMethods.getFarmerByEmail(entityManager, forgotPasswordDto.getEmailId());
        if (farmer == null) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }

        if (Objects.equals(forgotPasswordDto.getNewPassword(), forgotPasswordDto.getConfirmPassword())) {
            farmer.setPassword(bCryptPasswordEncoder.encode(forgotPasswordDto.getConfirmPassword()));
            farmer.setUpdateAt(System.currentTimeMillis());
            farmerRepo.save(farmer);
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.FARMER_NEW_PASSWORD_UPDATED, EMPTY_LIST));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.FARMER_NEW_PASSWORD_AND_CONFIRM_PASSWORD_NOT_MATCH, EMPTY_LIST));
        }
    }

    public double[] extractLatLngFromExif(MultipartFile file) throws IOException, ImageProcessingException {
        File convFile = File.createTempFile("upload_", ".jpg");
        try (FileOutputStream fos = new FileOutputStream(convFile)) {
            fos.write(file.getBytes());
        }

        Metadata metadata = ImageMetadataReader.readMetadata(convFile);
        GpsDirectory gpsDir = metadata.getFirstDirectoryOfType(GpsDirectory.class);
        for (Directory directory : metadata.getDirectories()) {
            for (Tag tag : directory.getTags()) {
                System.out.println(tag);
            }
        }
        System.out.println("gpsDirgpsDir " + gpsDir.getName());
        if (gpsDir != null) {
            GeoLocation geoLocation = gpsDir.getGeoLocation();
            System.out.println("sjsj " + geoLocation.getLatitude());
            if (geoLocation != null && !geoLocation.isZero()) {
                return new double[]{geoLocation.getLatitude(), geoLocation.getLongitude()};
            }
        }

        return null;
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
        if (product != null) {
            ProductResponseDto dto = new ProductResponseDto();
            Farmer farmer = product.getFarmer();
            if (farmer != null) {
                dto.setFarmerName(farmer.getFirstName() + " " + farmer.getLastName());
                dto.setFarmerEmail(farmer.getEmailId());
                dto.setFarmerId(farmer.getId());
            } else {
                return null;
            }
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setSoldCount(product.getSoldCount());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setWeight(product.getWeight());
            dto.setQuantity(product.getQuantity());
            dto.setCategory(product.getCategory());
            dto.setImageUrl(product.getImageUrl());
            dto.setIsActive(product.getIsActive());


            return dto;
        } else {
            return null;
        }
    }

    public List<OrderItemResponseDto> orderItemResponseDto(List<Orders> orders, Long farmerId) {
        return orders.stream()
                .flatMap(order -> order.getOrderItems().stream()
                        .map(item -> {
                            OrderItemResponseDto dto = new OrderItemResponseDto();
                            dto.setOrderId(order.getId());
                            dto.setFarmerId(farmerId);
                            dto.setTotalAmount(order.getTotalAmount());
                            dto.setOrderStatus(order.getOrderStatus());
                            dto.setPaymentStatus(order.getPaymentStatus());
                            dto.setOrderItemId(item.getId());
                            dto.setAddress(order.getDeliveryAddress());
                            dto.setProductId(item.getProduct().getId());
                            dto.setProductName(item.getProduct().getName());
                            dto.setPrice(item.getPrice());
                            dto.setQuantity(item.getQuantity());
                            return dto;
                        })
                )
                .collect(Collectors.toList());
    }

    public FarmerResponseDto toFarmerResponseDto(Farmer farmer) {
        if (farmer != null) {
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
        } else {
            return null;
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

}
