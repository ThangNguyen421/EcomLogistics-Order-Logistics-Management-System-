package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.*;
import com.example.EcomLogistics.exception.*;
import com.example.EcomLogistics.model.*;
import com.example.EcomLogistics.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        // Lấy thông tin user hiện tại
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            currentUser = userRepository.findByUsername(auth.getName()).orElse(null);
        }

        // 1. Tạo thực thể đơn hàng ở trạng thái PENDING
        Order order = new Order();
        order.setOrderSn("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomerName(request.getCustomerName());
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);
        order.setUser(currentUser);
        order = orderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 2. Duyệt qua từng sản phẩm trong giỏ hàng
        for (CartItemDto itemDto : request.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với ID: " + itemDto.getProductId()));

            // GỌI KHÓA BI QUAN: Đánh dấu dòng này trong DB để tránh tranh chấp từ các luồng khác
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm: " + product.getName()));

            // Kiểm tra lượng hàng tồn kho thực tế
            if (inventory.getStockQuantity() < itemDto.getQuantity()) {
                throw new InsufficientStockException("Sản phẩm " + product.getName() + " đã hết hàng hoặc không đủ số lượng trong kho!");
            }

            // Trừ số lượng kho thực tế và cộng vào lượng hàng giữ chỗ (reserved)
            inventory.setStockQuantity(inventory.getStockQuantity() - itemDto.getQuantity());
            inventory.setReservedQuantity(inventory.getReservedQuantity() + itemDto.getQuantity());
            inventory.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inventory);

            // 3. Lưu chi tiết sản phẩm của đơn hàng
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPrice(product.getPrice()); // Lưu giá tại thời điểm mua
            orderItemRepository.save(orderItem);

            // Tính tổng tiền
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse confirmOrder(Long id, ShipmentCreateRequest shipmentRequest) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));

        // Chỉ xác nhận khi đơn hàng ở trạng thái PENDING
        if (!"PENDING".equals(order.getStatus())) {
            throw new InvalidStatusException("Chỉ có thể xác nhận đơn hàng đang ở trạng thái CHỜ XỬ LÝ (PENDING)!");
        }

        order.setStatus("CONFIRMED");
        order.setConfirmedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(getCurrentUsername());
        order = orderRepository.save(order);

        // Tự động sinh vận đơn Shipment
        Shipment shipment = new Shipment();
        shipment.setOrder(order);
        shipment.setTrackingNumber("TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        shipment.setCarrier(shipmentRequest.getCarrier());
        shipment.setShippingAddress(shipmentRequest.getShippingAddress());
        shipment.setStatus("PENDING");
        shipment.setEstimatedDelivery(LocalDateTime.now().plusDays(3)); // Giao hàng dự kiến sau 3 ngày
        shipment.setUpdatedAt(LocalDateTime.now());
        shipmentRepository.save(shipment);

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));

        String currentStatus = order.getStatus();
        // Không thể hủy đơn hàng đã hoàn thành hoặc đã hủy trước đó
        if ("CANCELLED".equals(currentStatus) || "COMPLETED".equals(currentStatus)) {
            throw new InvalidStatusException("Không thể hủy đơn hàng đã hoàn thành hoặc đã bị hủy!");
        }

        // Hoàn trả số lượng hàng tạm giữ (reserved) về lại kho thực tế (stock)
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            // Áp dụng Khóa bi quan khi hoàn trả kho
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm: " + item.getProduct().getName()));

            inventory.setStockQuantity(inventory.getStockQuantity() + item.getQuantity());
            // Đảm bảo không giảm reserved_quantity xuống dưới 0
            inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - item.getQuantity()));
            inventory.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inventory);
        }

        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(getCurrentUsername());
        order = orderRepository.save(order);

        // Cập nhật trạng thái Shipment liên quan (nếu có) thành FAILED
        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus("FAILED");
            shipment.setUpdatedAt(LocalDateTime.now());
            shipmentRepository.save(shipment);
        });

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse shipOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));

        if (!"CONFIRMED".equals(order.getStatus())) {
            throw new InvalidStatusException("Chỉ có thể giao hàng cho đơn đã XÁC NHẬN (CONFIRMED)!");
        }

        order.setStatus("SHIPPING");
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(getCurrentUsername());
        order = orderRepository.save(order);

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus("OUT_FOR_DELIVERY");
            shipment.setUpdatedAt(LocalDateTime.now());
            shipmentRepository.save(shipment);
        });

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse completeOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));

        if (!"SHIPPING".equals(order.getStatus())) {
            throw new InvalidStatusException("Chỉ có thể hoàn thành đơn đang GIAO HÀNG (SHIPPING)!");
        }

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(getCurrentUsername());
        order = orderRepository.save(order);

        // Cập nhật tồn kho (giảm lượng reserved)
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm"));
            
            inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - item.getQuantity()));
            inventory.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inventory);
        }

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus("DELIVERED");
            shipment.setUpdatedAt(LocalDateTime.now());
            shipmentRepository.save(shipment);
        });

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse failOrder(Long id, String reason) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với ID: " + id));

        if (!"SHIPPING".equals(order.getStatus())) {
            throw new InvalidStatusException("Chỉ có thể báo lỗi cho đơn đang GIAO HÀNG (SHIPPING)!");
        }

        order.setStatus("FAILED");
        order.setCancelReason(reason);
        order.setUpdatedAt(LocalDateTime.now());
        order.setUpdatedBy(getCurrentUsername());
        order = orderRepository.save(order);

        shipmentRepository.findByOrderId(order.getId()).ifPresent(shipment -> {
            shipment.setStatus("FAILED");
            shipment.setUpdatedAt(LocalDateTime.now());
            shipmentRepository.save(shipment);
        });

        return mapToResponse(order);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "SYSTEM";
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<OrderItemResponse> itemResponses = items.stream().map(item -> OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .productSku(item.getProduct().getSku())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build()).collect(Collectors.toList());

        Shipment shipment = shipmentRepository.findByOrderId(order.getId()).orElse(null);
        String trackingNumber = (shipment != null) ? shipment.getTrackingNumber() : null;
        String carrier = (shipment != null) ? shipment.getCarrier() : null;
        String shipmentStatus = (shipment != null) ? shipment.getStatus() : null;

        return OrderResponse.builder()
                .id(order.getId())
                .orderSn(order.getOrderSn())
                .customerName(order.getCustomerName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .updatedBy(order.getUpdatedBy())
                .cancelReason(order.getCancelReason())
                .confirmedAt(order.getConfirmedAt())
                .completedAt(order.getCompletedAt())
                .userId(order.getUser() != null ? order.getUser().getId() : null)
                .username(order.getUser() != null ? order.getUser().getUsername() : null)
                .items(itemResponses)
                .trackingNumber(trackingNumber)
                .carrier(carrier)
                .shipmentStatus(shipmentStatus)
                .build();
    }
}