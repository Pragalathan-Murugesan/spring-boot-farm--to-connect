package com.example.spring_boot_learning.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDto {
    @Email(message = "EmailId name can't be null")
    private String emailId;
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\s]).{8,16}$",
            message = "Password should contain minimum 8 characters and maximum 16 characters with atleast one capital letter, " + "at-least one small letter, at-least one number , at-least one non-whitespace character")
    private String password;
}
