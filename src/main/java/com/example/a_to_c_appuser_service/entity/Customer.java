package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "id")
public class Customer extends AppUser {

    @Column(nullable = false, length = 100)
    private String address;

    @Column(nullable = false, length = 100)
    private Long createAt;

    private Long updatedAt;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    @OneToOne(mappedBy = "customer",fetch = FetchType.EAGER,cascade = CascadeType.ALL,orphanRemoval = true)
    private Cart cart;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Orders> orders;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications;
}
