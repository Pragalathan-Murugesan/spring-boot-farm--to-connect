package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

//@MappedSuperclass
@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@NoArgsConstructor
public abstract class AppUser {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    protected Long id;
    @Column(nullable=false)
    protected String emailId;
    @Column(nullable=false)
    protected String password;
    @Column(nullable=false)
    protected String firstName;
    @Column(nullable=false)
    protected String lastName;
    @Column(nullable=false)
    protected String mobileNumber;
    @Column(nullable=false)
    protected String role;
    @Column(nullable = false, length = 3)
    private Integer age;
    protected String otp;
    private Integer otpAttempts;
    private LocalDateTime otpExpiry;
    @OneToMany(mappedBy="user", fetch = FetchType.EAGER, cascade=CascadeType.ALL, orphanRemoval=true)
    protected Set<RoleMapping> roleMappings = new HashSet<>();
}

