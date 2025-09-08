package com.example.a_to_c_appuser_service.dto;


import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCustomerDto {

    @NotNull(message = "Id can't be null")
    @Positive(message = "Id must be greater than 0")
    private Long id;

    @NotNull(message = "Username name can't be null")
    @NotBlank(message = "Username name can't be null")
    private String firstName;

    @NotNull(message = "LastName name can't be null")
    @NotBlank(message = "LastName name can't be null")
    private String lastName;

    @NotNull(message = "Mobile number can't be null")
    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid mobile number")
    private String mobileNumber;

    @NotNull(message = "Age can't be null")
    @Positive(message = "Age must be greater than 0")
    private Integer age;

    @NotNull(message = "Address name can't be null")
    @NotBlank(message = "Address name can't be null")
    private String address;


}
