package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.ProductRequest;
import com.ecom.ecommrace.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

     ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
    ProductResponse getProductById(Long id);
    Page<ProductResponse> getAllProducts(Pageable pageable);
    Page<ProductResponse> searchProducts(String name, Pageable pageable);
    List<ProductResponse> getLowStockProducts(int threshold);
}
