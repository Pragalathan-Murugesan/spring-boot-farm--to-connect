package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.*;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.*;
import com.example.a_to_c_appuser_service.service.CustomerService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.FarmerCriteriaBuilderMethods;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.AuthUtils;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.*;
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

import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    //    private SparkSession sparkConfig;
    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final JavaMailSender mailSender;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final CustomerRepo userDetailsRepo;
    private final RoleMappingRepo roleMappingRepo;
    private final JwtUtil jwtUtil;
    private final ReviewRepo reviewRepo;
    private final ProductRepo productRepo;
    private final OrdersRepo ordersRepo;
    private final FarmerAccountManagementRepo farmerAccountManagementRepo;
    private final FarmerManagementRepo farmerManagementRepo;
    private final OrderItemRepo orderItemRepo;
    private final FarmerCriteriaBuilderMethods farmerCriteriaBuilderMethods;
    private final UserDetailsCriteriaBuildersMethods userDetailsCriteriaBuildersMethods;
    private final EntityManager entityManager;
    private Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;
    @Value(("${mail.username"))
    private String fromMail;


    @Override
    public ResponseEntity<ApiResponse<?>> customerSignUp(CustomerDto userDto) {

        if (!userDetailsCriteriaBuildersMethods.isUserEmailAvailable(entityManager, userDto.getEmailId(), userDto.getRole())) {
            logger.info(ErrorResponseConstants.USER_ALREADY_EXISTS, userDto.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.USER_ALREADY_EXISTS);
        }

        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, userDto.getRole());
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, userDto.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + userDto.getRole());
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, userDto.getEmailId());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Customer customer = new Customer();
        customer.setFirstName(userDto.getFirstName());
        customer.setLastName(userDto.getLastName());
        customer.setLat(userDto.getLat());
        customer.setLng(userDto.getLng());
        customer.setEmailId(userDto.getEmailId());
        customer.setPassword(bCryptPasswordEncoder.encode(userDto.getPassword()));
        customer.setMobileNumber(userDto.getMobileNumber());
        customer.setAge(userDto.getAge());
        customer.setRole(userDto.getRole());
        customer.setAddress(userDto.getAddress());
        customer.setCreateAt(System.currentTimeMillis());

        userDetailsRepo.save(customer);

        RoleMapping roleMapping = new RoleMapping();
        roleMapping.setUser(customer);
        roleMapping.setRoleMaster(roleMaster);
        roleMapping.setCreatedAt(System.currentTimeMillis());

        roleMappingRepo.save(roleMapping);

        logger.info(SuccessResponseConstants.SIGN_UP_SUCCESS, userDto.getEmailId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(SuccessResponseConstants.SIGN_UP_SUCCESS, EMPTY_LIST));
    }


    @Override
    public ResponseEntity<ApiResponse<?>> customerLogin(LoginDto loginDto) {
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
    public ResponseEntity<ApiResponse<?>> fetchCustomer(String customerEmailId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        CustomerResponseDto customerResponseDto = getCustomerResponse(userDetailsCriteriaBuildersMethods.fetchCustomerByEmailId(entityManager, customerEmailId));
        if (customerResponseDto == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_PROFILE_FETCHED_SUCCESS, customerResponseDto));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> updateCustomer(UpdateCustomerDto updateCustomerDto) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Customer checkedMobileNumber = userDetailsCriteriaBuildersMethods.checkMobileNumber(entityManager, updateCustomerDto.getMobileNumber());
        if (checkedMobileNumber != null) {
            logger.error(ErrorResponseConstants.CUSTOMER_MOBILE_NUMBER_ALREADY_EXISTS);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.CUSTOMER_MOBILE_NUMBER_ALREADY_EXISTS);
        }

        Customer customer = userDetailsCriteriaBuildersMethods.fetchCustomerById(entityManager, updateCustomerDto.getId());
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }

        customer.setFirstName(updateCustomerDto.getFirstName());
        customer.setLastName(updateCustomerDto.getLastName());
        customer.setMobileNumber(updateCustomerDto.getMobileNumber());
        customer.setAddress(updateCustomerDto.getAddress());
        customer.setAge(updateCustomerDto.getAge());
        customer.setUpdatedAt(System.currentTimeMillis());
        userDetailsRepo.save(customer);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_PROFILE_UPDATED_SUCCESS, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<?> sendForgotPasswordOtp(String customerEmailId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        String otp = String.format("%06d", new Random().nextInt(999999));

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Customer customer = userDetailsCriteriaBuildersMethods.fetchCustomerByEmailId(entityManager, customerEmailId);
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }
        customer.setOtp(bCryptPasswordEncoder.encode(otp));
        customer.setOtpExpiry(LocalDateTime.now().plusMinutes(2));
        customer.setOtpAttempts(0);
        customer.setUpdatedAt(System.currentTimeMillis());
        userDetailsRepo.save(customer);
        sendOtpEmail(fromMail, customerEmailId, otp);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_OTP_SUCCESS, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> verifyOTP(String customerEmailId, String otp) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Customer customer = userDetailsCriteriaBuildersMethods.fetchCustomerByEmailId(entityManager, customerEmailId);
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }
        if (customer.getOtpExpiry() == null || customer.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.OTP_EXPIRED, EMPTY_LIST));
        }
        if (customer.getOtpAttempts() >= 5) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.TOO_MANY_ATTEMPTS, EMPTY_LIST));
        }

        // Verify OTP
        if (!bCryptPasswordEncoder.matches(otp, customer.getOtp())) {
            customer.setOtpAttempts(customer.getOtpAttempts() + 1);
            userDetailsRepo.save(customer);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.INVALID_OTP, EMPTY_LIST));
        }
//        if (!Objects.equals(customer.getOtp(),otp)){
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.SOMETHING_WENT_WRONG, EMPTY_LIST));
//        }
        customer.setUpdatedAt(System.currentTimeMillis());
        customer.setOtp(null);
        customer.setOtpExpiry(null);
        customer.setOtpAttempts(0);
        userDetailsRepo.save(customer);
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
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        Customer customer = userDetailsCriteriaBuildersMethods.fetchCustomerByEmailId(entityManager, forgotPasswordDto.getEmailId());
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.CONFLICT, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }

        if (Objects.equals(forgotPasswordDto.getNewPassword(), forgotPasswordDto.getConfirmPassword())) {
            customer.setPassword(bCryptPasswordEncoder.encode(forgotPasswordDto.getConfirmPassword()));
            customer.setUpdatedAt(System.currentTimeMillis());
            userDetailsRepo.save(customer);
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_NEW_PASSWORD_UPDATED, EMPTY_LIST));
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_NEW_PASSWORD_AND_CONFIRM_PASSWORD_NOT_MATCH, EMPTY_LIST));
        }
    }

    @Override
    public ResponseEntity<?> placeOrder(PlaceOrderDto placeOrderDto) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);
        String otp = String.format("%06d", new Random().nextInt(999999));

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        Customer customer = userDetailsCriteriaBuildersMethods.fetchCustomerByEmailId(entityManager, AuthUtils.getCurrentUserEmail());
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
        }

        Product product = farmerCriteriaBuilderMethods.getProductByProductId(entityManager, placeOrderDto.getProductId());

        if (product == null) {
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        Farmer farmer = farmerCriteriaBuilderMethods.fetchFarmerById(entityManager, placeOrderDto.getFarmerId());

        if (farmer == null) {
            logger.error(ErrorResponseConstants.FARMER_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.FARMER_NOT_AVAILABLE);
        }

        if (product.getQuantity() <= 0) {
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_OUTOF_STOCK);
        }

        FarmerAccountManagement farmerAccountManagement = farmerCriteriaBuilderMethods.fetchAccountByFarmerId(entityManager, placeOrderDto.getFarmerId());


        if (farmerAccountManagement == null) {
            FarmerAccountManagement farmerAccountManagement1 = new FarmerAccountManagement();
            farmerAccountManagement1.setFarmer(farmer);
            farmerAccountManagement1.setCreatedAt(System.currentTimeMillis());
            farmerAccountManagement1.setCreditedAmount(placeOrderDto.getTotalAmount());
            farmerAccountManagement1.setQuantity(placeOrderDto.getQuantity());
            farmerAccountManagement1.setProductName(product.getName());
            farmerAccountManagementRepo.save(farmerAccountManagement1);
        } else {
            farmerAccountManagement.setFarmer(farmer);
            farmerAccountManagement.setUpdatedAt(System.currentTimeMillis());
            farmerAccountManagement.setCreditedAmount(farmerAccountManagement.getCreditedAmount() + placeOrderDto.getTotalAmount());
            farmerAccountManagement.setQuantity(farmerAccountManagement.getQuantity() + placeOrderDto.getQuantity());
            farmerAccountManagement.setProductName(product.getName());
            farmerAccountManagementRepo.save(farmerAccountManagement);
        }

        product.setQuantity(product.getQuantity() - placeOrderDto.getQuantity());
        product.setSoldCount(product.getSoldCount()+placeOrderDto.getQuantity());
        Orders orders = new Orders();
        orders.setCustomer(customer);
        orders.setFarmer(farmer);
        orders.setDeliveryAddress(placeOrderDto.getDeliveryAddress());
        orders.setOrderStatus(SuccessResponseConstants.ORDERED);
        orders.setLat(placeOrderDto.getLat());
        orders.setLng(placeOrderDto.getLng());
        orders.setPaymentStatus(SuccessResponseConstants.PAID);
        orders.setTotalAmount(placeOrderDto.getTotalAmount());
        orders.setOtp(bCryptPasswordEncoder.encode(otp));
        OrderItem orderItem = new OrderItem();
        orderItem.setOrders(orders);
        orderItem.setPrice(placeOrderDto.getPrice());
        orderItem.setProduct(product);
        orderItem.setCreatedAt(System.currentTimeMillis());
        orderItem.setQuantity(placeOrderDto.getQuantity());
        orders.addOrderItem(orderItem);
        orders.setCreatedAt(System.currentTimeMillis());

        FarmerManagement management = new FarmerManagement();
        management.setCustomer(customer);
        management.setCreatedAt(System.currentTimeMillis());
        management.setFarmer(farmer);
        management.setOrders(orders);
        management.setPrice(placeOrderDto.getPrice());
        management.setQuantity(placeOrderDto.getQuantity());
        management.setProduct(product);

        ordersRepo.save(orders);
        productRepo.save(product);
        farmerManagementRepo.save(management);

        sendOrderPlacedEmail(fromMail, farmer.getEmailId(), orders.getId(), product.getId(), product.getName(), placeOrderDto.getQuantity());
        sendOrderPlacedEmail(fromMail, customer.getEmailId(), orders.getId(), product.getName(), placeOrderDto.getQuantity(), customer.getAddress(), SuccessResponseConstants.CUSTOMER_TRACKING_LINK,otp);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.CUSTOMER_PLACED_ORDER, EMPTY_LIST));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchAllProduct( String category) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.ALL_PRODUCTS_FETCHED_SUCCESS, getFarmerProducts(category)));
    }

    @Override
    public ResponseEntity<ApiResponse<?>> fetchProductById(Long productId) {
        String role = AuthUtils.getCurrentUserRole();
        RoleMaster roleMaster = userDetailsCriteriaBuildersMethods.getByRole(entityManager, role);

        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, role);
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE);
        }
        if (!SuccessResponseConstants.CUSTOMER.equals(roleMaster.getRoleName())) {
            logger.warn(ErrorResponseConstants.INCORRECT_ROLE, AuthUtils.getCurrentUserEmail());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INCORRECT_ROLE);
        }

        ProductResponseDto farmerProducts = toProductResponseDto(farmerCriteriaBuilderMethods.getProductByProductId(entityManager, productId));
        if (farmerProducts == null) {
            logger.error(ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
            return buildSuccessResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.PRODUCT_NOT_AVAILABLE);
        }
        logger.info(SuccessResponseConstants.PRODUCT_FETCHED_SUCCESS);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(SuccessResponseConstants.PRODUCT_FETCHED_SUCCESS, farmerProducts));
    }

    public List<ProductResponseDto> getFarmerProducts( String category) {
        return farmerCriteriaBuilderMethods
                .fetchLatestProducts(entityManager,category)
                .stream()
                .map(p -> toProductResponseDto(p, category)) // ✅ pass category down
                .toList();
    }
    public ProductResponseDto toProductResponseDto(Product product, String requestedCategory) {
        if (product != null) {

            ProductResponseDto dto = new ProductResponseDto();
            List<Review> reviews = userDetailsCriteriaBuildersMethods.getReviewByProductId(entityManager,product.getId());

            Farmer farmer = product.getFarmer();
            if (farmer != null) {
                dto.setFarmerName(farmer.getFirstName() + " " + farmer.getLastName());
                dto.setFarmerEmail(farmer.getEmailId());
                dto.setFarmerId(farmer.getId());
            } else {
                return null;
            }
            List<ReviewResponseDto> reviewDtos = (reviews != null)
                    ? reviews.stream()
                    .map(r -> {
                        ReviewResponseDto reviewDto = new ReviewResponseDto();
                        reviewDto.setRating(r.getRating());
                        reviewDto.setComment(r.getComment());
                        reviewDto.setTitle(r.getTitle());
                        reviewDto.setPublicName(r.getPublicName());
                        reviewDto.setCreatedAt(r.getCreatedAt());
                        return reviewDto;
                    })
                    .toList()
                    : new ArrayList<>();

            if (Objects.equals(requestedCategory, SuccessResponseConstants.CATEGORY)) {
                dto.setCategory(requestedCategory);
            }else {
                dto.setCategory(product.getCategory());
            }
                dto.setReviews(reviewDtos);
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setSoldCount(product.getSoldCount());
            dto.setWeight(product.getWeight());
            dto.setQuantity(product.getQuantity());
            dto.setImageUrl(product.getImageUrl());
            dto.setIsActive(product.getIsActive());

            return dto;
        } else {
            return null;
        }
    }

    public ProductResponseDto toProductResponseDto(Product product) {
        if (product != null) {

            ProductResponseDto dto = new ProductResponseDto();
          List<Review> reviews = userDetailsCriteriaBuildersMethods.getReviewByProductId(entityManager,product.getId());

            Farmer farmer = product.getFarmer();
            if (farmer != null) {
                dto.setFarmerName(farmer.getFirstName() + " " + farmer.getLastName());
                dto.setFarmerEmail(farmer.getEmailId());
                dto.setFarmerId(farmer.getId());
            } else {
                return null;
            }
            List<ReviewResponseDto> reviewDtos = (reviews != null)
                    ? reviews.stream()
                    .map(r -> {
                        ReviewResponseDto reviewDto = new ReviewResponseDto();
                        reviewDto.setRating(r.getRating());
                        reviewDto.setComment(r.getComment());
                        reviewDto.setTitle(r.getTitle());
                        reviewDto.setPublicName(r.getPublicName());
                        reviewDto.setCreatedAt(r.getCreatedAt());
                        return reviewDto;
                    })
                    .toList()
                    : new ArrayList<>();

            dto.setReviews(reviewDtos);
            dto.setId(product.getId());
            dto.setName(product.getName());
            dto.setDescription(product.getDescription());
            dto.setPrice(product.getPrice());
            dto.setSoldCount(product.getSoldCount());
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

    private CustomerResponseDto getCustomerResponse(Customer customer) {

        CustomerResponseDto customerResponseDto = new CustomerResponseDto();
        if (customer == null) {
            logger.error(ErrorResponseConstants.CUSTOMER_NOT_AVAILABLE);
            return null;
        }
        customerResponseDto.setFirstName(customer.getFirstName());
        customerResponseDto.setLastName(customer.getLastName());
        customerResponseDto.setAddress(customer.getAddress());
        customerResponseDto.setAge(customer.getAge());
        customerResponseDto.setLat(customer.getLat());
        customerResponseDto.setLng(customer.getLng());
        customerResponseDto.setEmailId(customer.getEmailId());
        customerResponseDto.setMobileNumber(customer.getMobileNumber());
        customerResponseDto.setId(customer.getId());

        return customerResponseDto;
    }


    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {

        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));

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

    @Async
    public void sendOrderPlacedEmail(String from, String to, Long orderId, Long productId, String productName, Long quantity) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Farmer,\n\n");
        body.append("A new order has been placed.\n\n");
        body.append("Order ID: ").append(orderId).append("\n");
        body.append("Product ID: ").append(productId).append("\n");
        body.append("Product Name: ").append(productName).append("\n");
        body.append("Quantity: ").append(quantity).append("\n\n");
        body.append("Please check your dashboard for full details of this order.");
        body.append("\n\nBest regards,\nYour App Team");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("New Order Placed - Order ID: " + orderId);
        message.setText(body.toString());

        mailSender.send(message);
    }

    @Async
    public void sendOrderPlacedEmail(String from, String to, Long orderId, String productName, Long quantity, String deliveryAddress, String trackingLink,String otp) {
        StringBuilder body = new StringBuilder();
        body.append("Dear Customer,\n\n");
        body.append("Thank you for your purchase! Your order has been successfully placed.\n\n");
        body.append("Order Details:\n");
        body.append(" - Order ID: ").append(orderId).append("\n");
        body.append(" - Product: ").append(productName).append("\n");
        body.append(" - Quantity: ").append(quantity).append("\n");
        body.append(" - Delivery Address: ").append(deliveryAddress).append("\n\n");
        body.append("Your delivery OTP is: ").append(otp).append("\n\n");
        body.append("You can track your order here: ").append(trackingLink).append("\n\n");
        body.append("We’ll notify you once your order is shipped.\n\n");
        body.append("Best regards,\nYour App Team");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Order Confirmation - Order ID: " + orderId);
        message.setText(body.toString());

        mailSender.send(message);
    }


}
