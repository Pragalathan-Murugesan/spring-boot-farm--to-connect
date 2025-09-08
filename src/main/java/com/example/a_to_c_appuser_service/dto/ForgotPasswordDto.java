package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordDto {


    @NotNull(message = "EmailId can't be null")
    @Email(message = "EmailId name can't be null")
    private String emailId;

    @NotNull(message = "Otp can't be null")
    @NotBlank(message = "Otp can't be null")
    private String otp;

    @NotNull(message = "newPassword can't be null")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\s]).{8,16}$",
            message = "newPassword should contain minimum 8 characters and maximum 16 characters with atleast one capital letter, " + "at-least one small letter, at-least one number , at-least one non-whitespace character")
    private String newPassword;

    @NotNull(message = "confirmPassword can't be null")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\s]).{8,16}$",
            message = "confirmPassword should contain minimum 8 characters and maximum 16 characters with atleast one capital letter, " + "at-least one small letter, at-least one number , at-least one non-whitespace character")
    private String confirmPassword;
}
