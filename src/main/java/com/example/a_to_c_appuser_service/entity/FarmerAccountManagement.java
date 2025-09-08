package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.services.s3.endpoints.internal.Value;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FarmerAccountManagement {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private Long quantity;

    @Column(nullable = false)
    private Double creditedAmount;

    @Column(nullable = false)
    private Long createdAt;

    private Long updatedAt;

    @Column(nullable = false)
    private String productName;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "farmer_id", referencedColumnName = "id")
    private Farmer farmer;

}
