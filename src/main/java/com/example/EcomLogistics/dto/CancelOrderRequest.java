package com.example.EcomLogistics.dto;

import lombok.Data;

@Data
public class CancelOrderRequest {
    private String reason; // Lý do hủy (tùy chọn)
}
