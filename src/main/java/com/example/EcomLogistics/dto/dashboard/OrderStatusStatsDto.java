package com.example.EcomLogistics.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusStatsDto {
    private String status;
    private long count;
    private BigDecimal totalAmount;
}
