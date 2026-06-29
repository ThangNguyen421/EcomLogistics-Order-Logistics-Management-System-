package com.example.EcomLogistics.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 100)
    private String trackingNumber;

    @Column(nullable = false, length = 50)
    private String carrier; // GHN, GHTK, Viettel Post

    @Column(name = "shipping_address", nullable = false)
    private String shippingAddress;

    @Column(nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, PICKED_UP, OUT_FOR_DELIVERY, DELIVERED, FAILED

    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}
