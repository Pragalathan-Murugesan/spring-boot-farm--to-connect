package com.example.a_to_c_appuser_service.utility;

import com.example.a_to_c_appuser_service.constants.ErrorResponseConstants;
import com.example.a_to_c_appuser_service.exception.CustomAuthenticationEntryPoint;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.persistence.NoResultException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends GenericFilter {

    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    private Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    @Autowired
    public JwtAuthenticationFilter(CustomUserDetailsService userDetailsService, JwtUtil jwtUtil,
                                   CustomAuthenticationEntryPoint authenticationEntryPoint) {
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            String token = resolveToken(httpRequest);

            if (token != null && jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String role = jwtUtil.extractRole(token);

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null,
                                List.of(new SimpleGrantedAuthority(role)));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            chain.doFilter(request, response);
        } catch (UsernameNotFoundException | NoResultException ex) {
            logger.error("Error occur: "+ex.getMessage());
            authenticationEntryPoint.commence(httpRequest, httpResponse,
                    new BadCredentialsException(ErrorResponseConstants.NO_RESULT_FOUND_EXCEPTION, ex));
        } catch (ExpiredJwtException e) {
            logger.error("Error occur: "+e.getMessage());
            authenticationEntryPoint.commence(httpRequest, httpResponse,
                    new BadCredentialsException("Token expired", e));
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Error occur: "+e.getMessage());
            authenticationEntryPoint.commence(httpRequest, httpResponse,
                    new BadCredentialsException("Invalid token", e));
        } catch (AuthenticationException e) {
            logger.error("Error occur: "+e.getMessage());
            authenticationEntryPoint.commence(httpRequest, httpResponse, e);
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
