package com.example.EcomLogistics.controller;

import com.example.EcomLogistics.dto.ApiResponse;
import com.example.EcomLogistics.dto.CancelOrderRequest;
import com.example.EcomLogistics.dto.OrderCreateRequest;
import com.example.EcomLogistics.dto.OrderResponse;
import com.example.EcomLogistics.dto.ShipmentCreateRequest;
import com.example.EcomLogistics.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        OrderResponse newOrder = orderService.createOrder(request);
        return ResponseEntity.ok(ApiResponse.success(newOrder, "Tạo đơn hàng thành công"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.success(orders, "Lấy danh sách đơn hàng thành công"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        OrderResponse order = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success(order, "Lấy thông tin chi tiết đơn hàng thành công"));
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> confirmOrder(@PathVariable Long id, @Valid @RequestBody ShipmentCreateRequest shipmentRequest) {
        OrderResponse confirmed = orderService.confirmOrder(id, shipmentRequest);
        return ResponseEntity.ok(ApiResponse.success(confirmed, "Xác nhận đơn hàng và tạo vận đơn thành công"));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long id) {
        OrderResponse cancelled = orderService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponse.success(cancelled, "Hủy đơn hàng và hoàn trả tồn kho thành công"));
    }

    @PutMapping("/{id}/ship")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> shipOrder(@PathVariable Long id) {
        OrderResponse shipped = orderService.shipOrder(id);
        return ResponseEntity.ok(ApiResponse.success(shipped, "Chuyển đơn hàng sang trạng thái đang giao thành công"));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> completeOrder(@PathVariable Long id) {
        OrderResponse completed = orderService.completeOrder(id);
        return ResponseEntity.ok(ApiResponse.success(completed, "Hoàn thành đơn hàng thành công"));
    }

    @PutMapping("/{id}/fail")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> failOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        OrderResponse failed = orderService.failOrder(id, reason);
        return ResponseEntity.ok(ApiResponse.success(failed, "Đánh dấu đơn hàng giao thất bại thành công"));
    }
}