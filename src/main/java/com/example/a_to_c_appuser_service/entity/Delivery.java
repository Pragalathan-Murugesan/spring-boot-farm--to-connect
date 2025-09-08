package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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
    private Long orderId;
    private Long productId;
    private String deliveryAddress;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deliveryBoy_id", referencedColumnName = "id")
    private DeliveryBoy deliveryBoy;

}
