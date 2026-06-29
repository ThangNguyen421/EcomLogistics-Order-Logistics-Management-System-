package com.example.EcomLogistics.controller;

import com.example.EcomLogistics.dto.ApiResponse;
import com.example.EcomLogistics.dto.InventoryResponse;
import com.example.EcomLogistics.dto.InventoryUpdateDto;
import com.example.EcomLogistics.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory() {
        List<InventoryResponse> inventoryList = inventoryService.getAllInventory();
        return ResponseEntity.ok(ApiResponse.success(inventoryList, "Lấy danh sách tồn kho thành công"));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryByProductId(@PathVariable Long productId) {
        InventoryResponse inventory = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(inventory, "Lấy thông tin tồn kho sản phẩm thành công"));
    }

    @PutMapping("/restock")
    public ResponseEntity<ApiResponse<InventoryResponse>> restockProduct(@Valid @RequestBody InventoryUpdateDto dto) {
        InventoryResponse updated = inventoryService.restockProduct(dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Nhập kho sản phẩm thành công"));
    }
}
