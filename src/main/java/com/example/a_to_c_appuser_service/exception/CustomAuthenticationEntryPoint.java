package com.example.a_to_c_appuser_service.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("status", "error");
        errorResponse.put("message", authException.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));

//        String message = authException.getMessage();
//        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }

}
