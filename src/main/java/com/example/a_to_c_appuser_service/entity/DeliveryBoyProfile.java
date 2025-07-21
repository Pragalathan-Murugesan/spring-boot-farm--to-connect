package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@PrimaryKeyJoinColumn(name = "id")
public class DeliveryBoyProfile extends AppUser  {

    @Column(nullable = false, length = 100)
    private String licenceImge;

    @Column(nullable = false, length = 100)
    private Long createAt;

    private Long updateAt;

    private String location;

    @OneToOne(mappedBy = "deliveryBoyProfile", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private DeliveryBoy deliveryBoy;
}
