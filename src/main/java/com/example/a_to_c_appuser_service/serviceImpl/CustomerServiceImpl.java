package com.example.a_to_c_appuser_service.serviceImpl;

import com.example.a_to_c_appuser_service.config.ApiResponse;
import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.dto.LoginDto;
import com.example.a_to_c_appuser_service.dto.CustomerDto;
import com.example.a_to_c_appuser_service.entity.*;
import com.example.a_to_c_appuser_service.repo.CustomerRepo;
import com.example.a_to_c_appuser_service.repo.RoleMappingRepo;
import com.example.a_to_c_appuser_service.service.CustomerService;
import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.a_to_c_appuser_service.utility.JwtUtil;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

//    private SparkSession sparkConfig;
    private static final List<Object> EMPTY_LIST = Collections.emptyList();
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final CustomerRepo userDetailsRepo;
    private final RoleMappingRepo roleMappingRepo;
    private final JwtUtil jwtUtil;
    private final UserDetailsCriteriaBuildersMethods criteriaBuildersMethods;
    private final EntityManager entityManager;
    private Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;


    @Override
    public ResponseEntity<ApiResponse<?>> customerSignUp(CustomerDto userDto) {

        if (!criteriaBuildersMethods.isCustomerEmailAvailable(entityManager, userDto.getEmailId())) {
            logger.info(ErrorResponseConstants.USER_ALREADY_EXISTS, userDto.getEmailId());
            return buildErrorResponse(HttpStatus.CONFLICT, ErrorResponseConstants.USER_ALREADY_EXISTS);
        }

        RoleMaster roleMaster = criteriaBuildersMethods.getByRole(entityManager, userDto.getRole());
        if (roleMaster == null) {
            logger.warn(ErrorResponseConstants.INVALID_ROLE, userDto.getRole());
            return buildErrorResponse(HttpStatus.FORBIDDEN, ErrorResponseConstants.INVALID_ROLE + userDto.getRole());
        }

        Customer customer = new Customer();
        customer.setFirstName(userDto.getFirstName());
        customer.setLastName(userDto.getLastName());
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
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(SuccessResponseConstants.LOGIN_SUCCESS,EMPTY_LIST));
    }


    @Override
    public ResponseEntity<ApiResponse<?>> customerLogin(LoginDto loginDto) {
        AppUser user = criteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId());

        if (user == null) {
            logger.warn(ErrorResponseConstants.LOGIN_FAILED, loginDto.getEmailId());
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorResponseConstants.LOGIN_FAILED);
        }

        if (!SuccessResponseConstants.CUSTOMER.equals(user.getRole())) {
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
    public ResponseEntity<?> getDeviceListSpark() {

//        try {
//            String dbtableQuery = "(SELECT vehicle_number FROM vehicle WHERE is_active = 1) AS active_vehicles";
//
//            Dataset<Row> filteredDf = sparkConfig.read()
//                    .format("jdbc")
//                    .option("url", "jdbc:postgresql://3.111.233.22:5532/devdb?prepareThreshold=0")
//                    .option("dbtable", dbtableQuery)
//                    .option("user", "timescaledb")
//                    .option("password", "password")
//                    .option("driver", "org.postgresql.Driver")
//                    .option("fetchsize", "1000")
//                    .load();
//
//             filteredDf.select("vehicle_number")
//                    .as(Encoders.STRING())
//                    .collectAsList();
//            return ResponseEntity.ok(new ApiResponse<>(SuccessResponseConstants.LOGIN_SUCCESS, "userInfo"));
//
//
//        } catch (Exception e) {
//            logger.error("Error retrieving devices for user {}: {}", "userId", e.getMessage(), e);
//        }

        return null;
    }

    private ResponseEntity<ApiResponse<?>> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiResponse<>(ErrorResponseConstants.ERROR, message));
    }

    private ResponseEntity<ApiResponse<?>> buildSuccessResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus).body(new ApiResponse<>(message, EMPTY_LIST));

    }


}
