package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@PrimaryKeyJoinColumn(name = "id")
public class DeliveryBoy extends AppUser  {

    @Column(nullable = false, length = 100)
    private Long createAt;

    private Long updateAt;

    @OneToOne
    @JoinColumn(name = "delivery_boy_profile_id")
    private DeliveryBoyProfile deliveryBoyProfile;

    @OneToMany(mappedBy = "deliveryBoy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Delivery> deliveries;


}
