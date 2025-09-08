package com.example.a_to_c_appuser_service.dto;


import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {

    @NotNull(message = "Username name can't be null")
    @NotBlank(message = "Username name can't be null")
    private String firstName;

    @NotNull(message = "LastName name can't be null")
    @NotBlank(message = "LastName name can't be null")
    private String lastName;

    @NotNull(message = "EmailId can't be null")
    @Email(message = "EmailId name can't be null")
    private String emailId;

    @NotNull(message = "Mobile number can't be null")
    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid mobile number")
    private String mobileNumber;

    @NotNull(message = "Password can't be null")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\s]).{8,16}$",
            message = "Password should contain minimum 8 characters and maximum 16 characters with atleast one capital letter, " + "at-least one small letter, at-least one number , at-least one non-whitespace character")
    private String password;

    @NotNull(message = "Age can't be null")
    @Positive(message = "Age must be greater than 0")
    private Integer age;

    @NotNull(message = "Address can't be null")
    @NotBlank(message = "Address can't be null")
    private String address;

    @NotNull(message = "Role can't be null")
    @NotBlank(message = "Role can't be null")
    private String role;

    @NotNull(message = "Lat can't be null")
    @Positive(message = "Lat must be greater than 0")
    private Double lat;

    @NotNull(message = "Lang can't be null")
    @Positive(message = "Lang must be greater than 0")
    private Double lng;

}
