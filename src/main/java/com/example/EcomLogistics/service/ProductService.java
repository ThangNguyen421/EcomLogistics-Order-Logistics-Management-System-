package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.ProductDto;
import com.example.EcomLogistics.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    List<ProductResponse> getAllProducts();
    ProductResponse getProductById(Long id);
    ProductResponse createProduct(ProductDto dto);
    ProductResponse updateProduct(Long id, ProductDto dto);
    void deleteProduct(Long id);
}
