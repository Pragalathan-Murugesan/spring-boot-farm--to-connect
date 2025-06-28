package com.example.spring_boot_learning.serviceImpl;

import com.example.spring_boot_learning.config.ApiResponse;
import com.example.spring_boot_learning.config.Constant;
import com.example.spring_boot_learning.dto.LoginDto;
import com.example.spring_boot_learning.dto.UserDto;
import com.example.spring_boot_learning.entity.UserDetails;
import com.example.spring_boot_learning.repo.UserDetailsRepo;
import com.example.spring_boot_learning.service.UserDetailsService;
import com.example.spring_boot_learning.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import com.example.spring_boot_learning.utility.JwtUtil;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    @Autowired
    private UserDetailsRepo userDetailsRepo;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserDetailsCriteriaBuildersMethods criteriaBuildersMethods;

    @Value("${jwt.expiration.seconds}")
    private Long expirationTime;

    @PersistenceContext
    private EntityManager entityManager;


    @Autowired
    public UserDetailsServiceImpl(BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    public ResponseEntity<ApiResponse> signUp(UserDto userDto) {
        if (criteriaBuildersMethods.findEmailId(entityManager, userDto.getEmailId())) {
            UserDetails userDetails = new UserDetails();
            userDetails.setUserName(userDto.getUserName());
            userDetails.setPassword(bCryptPasswordEncoder.encode(userDto.getPassword()));
            userDetails.setAge(userDto.getAge());
            userDetails.setEmailId(userDto.getEmailId());
            userDetailsRepo.save(userDetails);
            logger.info(Constant.SIGN_UP_SUCCESS);
            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(Constant.SIGN_UP_SUCCESS, new ArrayList()));
        } else {
            logger.info(Constant.USER_ALREADY_EXISTS);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse<>(Constant.USER_ALREADY_EXISTS, new ArrayList()));
        }
    }

    @Override
    public ResponseEntity<ApiResponse> login(LoginDto loginDto) {
        long expirationMillis = expirationTime * 1000;

        long expiryTimestampInSeconds = (System.currentTimeMillis() + expirationMillis) / 1000;
        UserDetails userDetails = criteriaBuildersMethods.checkPassword(entityManager, loginDto.getEmailId());
        if (userDetails != null) {
            if (bCryptPasswordEncoder.matches(loginDto.getPassword(), userDetails.getPassword())) {
                String token = jwtUtil.generateToken(loginDto.getPassword());
                LinkedHashMap<String, Object> userDataInfo = new LinkedHashMap<>();
                userDataInfo.put(Constant.USERNAME, userDetails.getUserName());
                userDataInfo.put(Constant.EMAIL_ID, userDetails.getEmailId());
                userDataInfo.put(Constant.AGE, userDetails.getAge());
                userDataInfo.put(Constant.TOKEN, token);
                userDataInfo.put(Constant.EXPIRED_TIME, expiryTimestampInSeconds);
                logger.info(Constant.LOGIN_SUCCESS, loginDto.getEmailId());
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(Constant.LOGIN_SUCCESS, userDataInfo));
            } else {
                logger.info(Constant.INCORRECT_PASSWORD);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(Constant.ERROR, Constant.INCORRECT_PASSWORD));
            }
        } else {
            logger.info(Constant.LOGIN_FAILED, loginDto.getEmailId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(Constant.ERROR, Constant.LOGIN_FAILED));
        }
    }
}
