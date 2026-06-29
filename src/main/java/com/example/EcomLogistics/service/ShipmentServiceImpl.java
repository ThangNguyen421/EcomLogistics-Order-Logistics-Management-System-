package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.ShipmentResponse;
import com.example.EcomLogistics.exception.*;
import com.example.EcomLogistics.model.*;
import com.example.EcomLogistics.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShipmentServiceImpl implements ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAllShipments() {
        return shipmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentById(Long id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vận đơn không tồn tại với ID: " + id));
        return mapToResponse(shipment);
    }

    @Override
    @Transactional(readOnly = true)
    public ShipmentResponse getShipmentByOrderId(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vận đơn cho đơn hàng ID: " + orderId));
        return mapToResponse(shipment);
    }

    @Override
    @Transactional
    public ShipmentResponse updateShipmentStatus(Long id, String status) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vận đơn không tồn tại với ID: " + id));

        String currentStatus = shipment.getStatus();
        if ("DELIVERED".equals(currentStatus) || "FAILED".equals(currentStatus)) {
            throw new InvalidStatusException("Vận đơn đã hoàn thành hoặc thất bại, không thể cập nhật thêm trạng thái!");
        }

        // Cập nhật trạng thái vận chuyển
        shipment.setStatus(status);
        shipment.setUpdatedAt(LocalDateTime.now());
        shipment = shipmentRepository.save(shipment);

        Order order = shipment.getOrder();

        if ("DELIVERED".equals(status)) {
            // GIAO HÀNG THÀNH CÔNG: Hoàn thành đơn hàng, trừ vĩnh viễn số lượng tạm giữ (reserved_quantity)
            order.setStatus("COMPLETED");
            orderRepository.save(order);

            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            for (OrderItem item : items) {
                // Áp dụng Khóa bi quan
                Inventory inventory = inventoryRepository.findByProductIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm: " + item.getProduct().getName()));

                inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - item.getQuantity()));
                inventory.setUpdatedAt(LocalDateTime.now());
                inventoryRepository.save(inventory);
            }
        } else if ("FAILED".equals(status)) {
            // GIAO HÀNG THẤT BẠI: Hủy đơn hàng, trả hàng tạm giữ về lại kho thực tế
            order.setStatus("CANCELLED");
            orderRepository.save(order);

            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            for (OrderItem item : items) {
                // Áp dụng Khóa bi quan
                Inventory inventory = inventoryRepository.findByProductIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm: " + item.getProduct().getName()));

                inventory.setStockQuantity(inventory.getStockQuantity() + item.getQuantity());
                inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - item.getQuantity()));
                inventory.setUpdatedAt(LocalDateTime.now());
                inventoryRepository.save(inventory);
            }
        } else if ("PICKED_UP".equals(status) || "OUT_FOR_DELIVERY".equals(status)) {
            // Đang giao hàng
            order.setStatus("SHIPPING");
            orderRepository.save(order);
        }

        return mapToResponse(shipment);
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {
        return ShipmentResponse.builder()
                .id(shipment.getId())
                .orderId(shipment.getOrder().getId())
                .orderSn(shipment.getOrder().getOrderSn())
                .customerName(shipment.getOrder().getCustomerName())
                .trackingNumber(shipment.getTrackingNumber())
                .carrier(shipment.getCarrier())
                .shippingAddress(shipment.getShippingAddress())
                .status(shipment.getStatus())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .updatedAt(shipment.getUpdatedAt())
                .build();
    }
}
