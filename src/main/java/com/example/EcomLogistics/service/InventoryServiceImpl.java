package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.InventoryResponse;
import com.example.EcomLogistics.dto.InventoryUpdateDto;
import com.example.EcomLogistics.exception.ResourceNotFoundException;
import com.example.EcomLogistics.model.Inventory;
import com.example.EcomLogistics.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho cho sản phẩm ID: " + productId));
        return mapToResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse restockProduct(InventoryUpdateDto dto) {
        // ĐẢM BẢO AN TOÀN TRANH CHẤP: Khóa bi quan khi cập nhật số lượng kho
        Inventory inventory = inventoryRepository.findByProductIdForUpdate(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin kho cho sản phẩm ID: " + dto.getProductId()));

        inventory.setStockQuantity(inventory.getStockQuantity() + dto.getQuantity());
        inventory.setUpdatedAt(LocalDateTime.now());
        inventory = inventoryRepository.save(inventory);

        return mapToResponse(inventory);
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProduct().getId())
                .productName(inventory.getProduct().getName())
                .productSku(inventory.getProduct().getSku())
                .stockQuantity(inventory.getStockQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}
