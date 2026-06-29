package com.example.EcomLogistics.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderCreateRequest {
    private String customerName;
    private List<CartItemDto> items;
}