package com.example.a_to_c_appuser_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDto {
    @NotNull(message = "EmailId can't be null")
    @Email(message = "EmailId name can't be null")
    private String emailId;

    @NotNull(message = "Password can't be null")
    @NotBlank(message = "Password can't be null")
    private String password;

    @NotNull(message = "role can't be null")
    @NotBlank(message = "role can't be null")
    private String role;
}
