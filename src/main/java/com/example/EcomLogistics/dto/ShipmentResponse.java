package com.example.EcomLogistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentResponse {
    private Long id;
    private Long orderId;
    private String orderSn;
    private String customerName;
    private String trackingNumber;
    private String carrier;
    private String shippingAddress;
    private String status;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime updatedAt;
}
