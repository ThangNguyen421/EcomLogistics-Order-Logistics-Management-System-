package com.example.EcomLogistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private String orderSn;
    private String customerName;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String updatedBy;
    private String cancelReason;
    private LocalDateTime confirmedAt;
    private LocalDateTime completedAt;
    private Long userId;
    private String username;
    private List<OrderItemResponse> items;
    private String trackingNumber; // null nếu chưa có shipment
    private String carrier;
    private String shipmentStatus;
}
