package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.ShipmentResponse;

import java.util.List;

public interface ShipmentService {
    List<ShipmentResponse> getAllShipments();
    ShipmentResponse getShipmentById(Long id);
    ShipmentResponse getShipmentByOrderId(Long orderId);
    ShipmentResponse updateShipmentStatus(Long id, String status);
}
