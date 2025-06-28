package com.example.spring_boot_learning.dto;


import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

    @NotNull(message = "Username name can't be null")
    @NotBlank(message = "Username name can't be null")
    private String userName;
    @Email(message = "EmailId name can't be null")
    private String emailId;
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\s]).{8,16}$",
            message = "Password should contain minimum 8 characters and maximum 16 characters with atleast one capital letter, " + "at-least one small letter, at-least one number , at-least one non-whitespace character")
    private String password;
    @NotNull(message = "Age can't be null")
    @Positive(message = "Age must be greater than 0")
    private Integer age;
//    @NotNull(message = "Role can't be null")
//    @NotBlank(message = "Role can't be null")
//    private String role;


}
