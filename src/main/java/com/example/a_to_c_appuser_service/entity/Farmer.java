package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@PrimaryKeyJoinColumn(name = "id")
public class Farmer extends AppUser {

    @Column(nullable = false, length = 100)
    private String farmerType;

    @Column(nullable = false)
    private String pattaOrChittaImageUrl;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    @Column(nullable = false)
    private String addressProofImageUrl;

    @Column(nullable = false)
    private String geoStromFarmingLandImageUrl;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private Long createdAt;

    private Long updateAt;

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products;

    @OneToMany(mappedBy = "farmer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Orders> orders;

    @OneToOne(mappedBy = "farmer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private FarmerAccountManagement account;

}
