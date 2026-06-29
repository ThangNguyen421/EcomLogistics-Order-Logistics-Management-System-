package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.ProductDto;
import com.example.EcomLogistics.dto.ProductResponse;
import com.example.EcomLogistics.exception.ResourceNotFoundException;
import com.example.EcomLogistics.model.Inventory;
import com.example.EcomLogistics.model.Product;
import com.example.EcomLogistics.repository.InventoryRepository;
import com.example.EcomLogistics.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với ID: " + id));
        return mapToResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductDto dto) {
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new IllegalArgumentException("Mã SKU '" + dto.getSku() + "' đã tồn tại trên hệ thống!");
        }

        Product product = new Product();
        product.setSku(dto.getSku());
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setCreatedAt(LocalDateTime.now());
        product = productRepository.save(product);

        // Khởi tạo tồn kho bằng 0 cho sản phẩm mới
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setStockQuantity(0);
        inventory.setReservedQuantity(0);
        inventory.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với ID: " + id));

        // Kiểm tra trùng lặp SKU
        if (!product.getSku().equals(dto.getSku()) && productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new IllegalArgumentException("Mã SKU '" + dto.getSku() + "' đã tồn tại!");
        }

        product.setSku(dto.getSku());
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product = productRepository.save(product);

        return mapToResponse(product);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại với ID: " + id));

        // Sử dụng Lock bi quan khi xóa để đảm bảo an toàn tranh chấp
        Inventory inventory = inventoryRepository.findByProductIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho của sản phẩm ID: " + id));

        inventoryRepository.delete(inventory);
        productRepository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {
        // Chỉ đọc thông tin kho, không áp dụng Khóa để tránh deadlock
        Inventory inventory = inventoryRepository.findByProductId(product.getId()).orElse(null);
        int stock = (inventory != null) ? inventory.getStockQuantity() : 0;
        int reserved = (inventory != null) ? inventory.getReservedQuantity() : 0;

        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .price(product.getPrice())
                .stockQuantity(stock)
                .reservedQuantity(reserved)
                .createdAt(product.getCreatedAt())
                .build();
    }
}
