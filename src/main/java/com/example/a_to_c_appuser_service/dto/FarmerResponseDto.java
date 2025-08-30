package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class FarmerResponseDto {

    private Long id;
    private String firstName;
    private String lastName;

    private String emailId;
    private String status;

    private String mobileNumber;
    private Integer age;

    private String role;

    private String farmerType;

    private String pattaOrChittaImageUrl;
    private String reason;

    private String addressProofImageUrl;

    private String geoStromFarmingLandImageUrl;
    private Long createdAt;

}
