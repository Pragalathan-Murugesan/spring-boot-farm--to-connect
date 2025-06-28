package com.example.spring_boot_learning.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Table(name = "userDetails")
@AllArgsConstructor
@NoArgsConstructor
public class UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer Id;
    private String userName;
    private String emailId;
    private String password;
    private Integer age;
    private String role;
    private Long createAt;
    private Long updatedAt;
}
