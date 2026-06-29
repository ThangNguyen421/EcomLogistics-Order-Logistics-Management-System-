package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.dashboard.DashboardSummaryDto;
import com.example.EcomLogistics.dto.dashboard.OrderStatusStatsDto;
import com.example.EcomLogistics.dto.dashboard.TopProductDto;
import com.example.EcomLogistics.model.Order;
import com.example.EcomLogistics.model.OrderItem;
import com.example.EcomLogistics.model.Product;
import com.example.EcomLogistics.repository.InventoryRepository;
import com.example.EcomLogistics.repository.OrderItemRepository;
import com.example.EcomLogistics.repository.OrderRepository;
import com.example.EcomLogistics.repository.ProductRepository;
import com.example.EcomLogistics.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        List<Order> allOrders = orderRepository.findAll();
        
        long totalOrders = allOrders.size();
        long pendingOrders = allOrders.stream().filter(o -> "PENDING".equals(o.getStatus())).count();
        long completedOrders = allOrders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count();
        long cancelledOrders = allOrders.stream().filter(o -> "CANCELLED".equals(o.getStatus())).count();
        
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalProducts = productRepository.count();
        long lowStockProducts = inventoryRepository.findAll().stream()
                .filter(i -> i.getStockQuantity() < 5)
                .count();
                
        long totalUsers = userRepository.count();

        return DashboardSummaryDto.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .totalRevenue(totalRevenue)
                .totalProducts(totalProducts)
                .lowStockProducts(lowStockProducts)
                .totalUsers(totalUsers)
                .build();
    }

    @Transactional(readOnly = true)
    public List<OrderStatusStatsDto> getOrderStatusStats() {
        List<Order> allOrders = orderRepository.findAll();
        Map<String, List<Order>> ordersByStatus = allOrders.stream()
                .collect(Collectors.groupingBy(Order::getStatus));

        List<OrderStatusStatsDto> stats = new ArrayList<>();
        ordersByStatus.forEach((status, orders) -> {
            long count = orders.size();
            BigDecimal amount = orders.stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.add(new OrderStatusStatsDto(status, count, amount));
        });

        return stats;
    }

    @Transactional(readOnly = true)
    public List<TopProductDto> getTopProducts(int limit) {
        List<OrderItem> allItems = orderItemRepository.findAll();
        
        // Nhóm theo product và tính tổng quantity
        Map<Product, Long> productQuantities = new HashMap<>();
        for (OrderItem item : allItems) {
            Product product = item.getProduct();
            productQuantities.put(product, productQuantities.getOrDefault(product, 0L) + item.getQuantity());
        }

        // Sắp xếp giảm dần theo số lượng
        return productQuantities.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(e -> TopProductDto.builder()
                        .productId(e.getKey().getId())
                        .productName(e.getKey().getName())
                        .sku(e.getKey().getSku())
                        .totalQuantitySold(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }
}
