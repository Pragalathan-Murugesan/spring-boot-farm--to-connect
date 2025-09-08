package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateFarmerDto {

    @NotNull(message = "Age can't be null")
    @Positive(message = "Age must be greater than 0")
    private Integer age;

    @NotNull(message = "Age can't be null")
    @Positive(message = "Age must be greater than 0")
    private Long id;

    @NotNull(message = "Mobile number can't be null")
    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid mobile number")
    private String mobileNumber;

    @NotNull(message = "pattaOrChittaImage can't be null")
    private MultipartFile pattaOrChittaImageUrl;

    @NotNull(message = "addressProofImage can't be null")
    private MultipartFile addressProofImageUrl;

    @NotNull(message = "geoStromFarmingLandImage can't be null")
    private MultipartFile geoStromFarmingLandImageUrl;

}
