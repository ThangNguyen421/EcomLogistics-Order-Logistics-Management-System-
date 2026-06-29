package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.CartItemDto;
import com.example.EcomLogistics.dto.OrderCreateRequest;
import com.example.EcomLogistics.dto.OrderResponse;
import com.example.EcomLogistics.model.Inventory;
import com.example.EcomLogistics.model.Product;
import com.example.EcomLogistics.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test") // Sử dụng profile test (H2 in-memory db) để chạy độc lập
public class OrderConcurrencyTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ShipmentRepository shipmentRepository;

    private Product testProduct;

    @BeforeEach
    public void setUp() {
        // Dọn sạch database trước mỗi lần test
        orderItemRepository.deleteAll();
        shipmentRepository.deleteAll();
        orderRepository.deleteAll();
        inventoryRepository.deleteAll();
        productRepository.deleteAll();

        // Tạo sản phẩm test
        Product product = new Product();
        product.setSku("TEST-PROD");
        product.setName("Sản phẩm kiểm thử đồng thời");
        product.setPrice(BigDecimal.valueOf(100.00));
        product.setCreatedAt(LocalDateTime.now());
        testProduct = productRepository.save(product);

        // Khởi tạo kho chỉ có 3 sản phẩm
        Inventory inventory = new Inventory();
        inventory.setProduct(testProduct);
        inventory.setStockQuantity(3);
        inventory.setReservedQuantity(0);
        inventory.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    @Test
    public void testConcurrentOrderCreation_PessimisticLock() throws InterruptedException {
        int numberOfThreads = 10;
        ExecutorService service = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Chuẩn bị request mua 1 sản phẩm
        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerName("Người mua đồng thời");
        List<CartItemDto> items = new ArrayList<>();
        CartItemDto item = new CartItemDto();
        item.setProductId(testProduct.getId());
        item.setQuantity(1);
        items.add(item);
        request.setItems(items);

        // Tạo 10 luồng mua hàng đồng thời
        for (int i = 0; i < numberOfThreads; i++) {
            service.submit(() -> {
                try {
                    startLatch.await(); // Đợi tín hiệu xuất phát cùng lúc
                    orderService.createOrder(request);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.out.println("Giao dịch thất bại (dự kiến): " + e.getMessage());
                } finally {
                    endLatch.countDown();
                }
            });
        }

        // Bật đèn xanh cho tất cả luồng chạy đồng loạt
        startLatch.countDown();
        endLatch.await(5, TimeUnit.SECONDS);
        service.shutdown();

        // KIỂM TRA KẾT QUẢ:
        // 1. Chỉ có đúng 3 giao dịch đặt hàng thành công vì kho chỉ có 3 cái
        assertEquals(3, successCount.get(), "Số đơn hàng thành công phải đúng bằng số tồn kho ban đầu (3)");
        // 2. 7 giao dịch còn lại phải thất bại do hết hàng
        assertEquals(7, failureCount.get(), "Số đơn hàng thất bại phải là 7");

        // 3. Kiểm tra lượng tồn kho thực tế sau khi đặt hàng
        Inventory inventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
        assertEquals(0, inventory.getStockQuantity(), "Tồn kho thực tế (stock_quantity) phải về 0");
        assertEquals(3, inventory.getReservedQuantity(), "Lượng hàng giữ chỗ (reserved_quantity) phải là 3");

        // 4. Số lượng hóa đơn lưu trữ thực tế trong DB phải là 3
        long orderCount = orderRepository.count();
        assertEquals(3, orderCount, "Tổng số hóa đơn lưu trong DB phải bằng 3");
    }
}
