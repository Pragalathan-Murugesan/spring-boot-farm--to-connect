package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private Double totalAmount;

    @Column(nullable = false)
    private String paymentStatus;

    @Column(nullable = false)
    private String orderStatus;

    @Column(nullable = false)
    private String deliveryAddress;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;
    @Column(nullable = false)
    private Long createdAt;

    private Long updatedAt;

    protected String otp;
    private Integer otpAttempts;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id",referencedColumnName = "id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "farmer_id",referencedColumnName = "id")
    private Farmer farmer;

    @OneToMany(mappedBy = "orders", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrders(this);
    }

}
