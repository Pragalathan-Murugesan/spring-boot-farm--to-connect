package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private Long assignedAt;

    private Long updateAt;

    private Long deliveredAt;

    private Long deliveryStatus;

    private String deliveryAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deliveryBoy_id",referencedColumnName = "id")
    private DeliveryBoy deliveryBoy;



}
