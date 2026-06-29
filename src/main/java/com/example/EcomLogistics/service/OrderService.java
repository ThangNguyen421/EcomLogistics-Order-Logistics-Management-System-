package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.OrderCreateRequest;
import com.example.EcomLogistics.dto.OrderResponse;
import com.example.EcomLogistics.dto.ShipmentCreateRequest;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderCreateRequest request);
    List<OrderResponse> getAllOrders();
    OrderResponse getOrderById(Long id);
    OrderResponse confirmOrder(Long id, ShipmentCreateRequest shipmentRequest);
    OrderResponse cancelOrder(Long id);
    OrderResponse shipOrder(Long id);
    OrderResponse completeOrder(Long id);
    OrderResponse failOrder(Long id, String reason);
}