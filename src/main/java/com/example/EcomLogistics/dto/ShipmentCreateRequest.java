package com.example.EcomLogistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShipmentCreateRequest {
    @NotBlank(message = "Đơn vị vận chuyển không được để trống")
    private String carrier;

    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    private String shippingAddress;
}
