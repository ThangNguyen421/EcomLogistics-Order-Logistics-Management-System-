package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.InventoryResponse;
import com.example.EcomLogistics.dto.InventoryUpdateDto;

import java.util.List;

public interface InventoryService {
    List<InventoryResponse> getAllInventory();
    InventoryResponse getInventoryByProductId(Long productId);
    InventoryResponse restockProduct(InventoryUpdateDto dto);
}
