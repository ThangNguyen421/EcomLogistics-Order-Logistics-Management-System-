package com.example.EcomLogistics.controller;

import com.example.EcomLogistics.dto.ApiResponse;
import com.example.EcomLogistics.dto.dashboard.DashboardSummaryDto;
import com.example.EcomLogistics.dto.dashboard.OrderStatusStatsDto;
import com.example.EcomLogistics.dto.dashboard.TopProductDto;
import com.example.EcomLogistics.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_STAFF')")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary(), "Lấy thông tin tổng quan thành công"));
    }

    @GetMapping("/orders/status")
    public ResponseEntity<ApiResponse<List<OrderStatusStatsDto>>> getOrderStatusStats() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getOrderStatusStats(), "Lấy thống kê trạng thái đơn hàng thành công"));
    }

    @GetMapping("/top-products")
    public ResponseEntity<ApiResponse<List<TopProductDto>>> getTopProducts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getTopProducts(limit), "Lấy danh sách sản phẩm bán chạy thành công"));
    }
}
