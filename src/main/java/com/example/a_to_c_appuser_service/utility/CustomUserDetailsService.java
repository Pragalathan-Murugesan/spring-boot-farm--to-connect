package com.example.a_to_c_appuser_service.utility;

import com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods.UserDetailsCriteriaBuildersMethods;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {


    private final UserDetailsCriteriaBuildersMethods criteriaBuildersMethods;

    //    @PersistenceContext
    private final EntityManager entityManager;

    @Autowired
    public CustomUserDetailsService(UserDetailsCriteriaBuildersMethods criteriaBuildersMethods, EntityManager entityManager) {
        this.criteriaBuildersMethods = criteriaBuildersMethods;
        this.entityManager = entityManager;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.example.a_to_c_appuser_service.entity.AppUser authDetails = criteriaBuildersMethods.loadByUserName(entityManager, username);

        if (authDetails == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(authDetails.getEmailId())
                .password("{noop}" + authDetails.getPassword())
                .roles(authDetails.getRole())
                .build();
    }
}
