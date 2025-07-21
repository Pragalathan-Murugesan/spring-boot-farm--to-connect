package com.example.a_to_c_appuser_service.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T>{

    private String message;
    private T data;
    private String status;
    private String error;
    private Map<String, String> errorMessage;

    public ApiResponse(String message, T data){
      this.message = message;
      this.data = data;
    }

    public ApiResponse(String status, String error){
        this.status = status;
        this.error = error;
    }

    public ApiResponse(String status, Map<String, String> errorMessage){
        this.status = status;
        this.errorMessage = errorMessage;
    }

}
