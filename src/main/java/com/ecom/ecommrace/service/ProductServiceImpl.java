package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.ProductRequest;
import com.ecom.ecommrace.dto.response.ProductResponse;
import com.ecom.ecommrace.entity.Product;
import com.ecom.ecommrace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;


    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());

        Product saved = productRepository.save(product);

        return mapToResponse(saved);


    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());

        Product update = productRepository.save(product);

        return mapToResponse(update);

    }

    @Override
    public void deleteProduct(Long id) {

        if(!productRepository.existsById(id)){
            throw  new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);

    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->new RuntimeException("product not found"));
                return mapToResponse(product);
    }

    @Override
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public Page<ProductResponse> searchProducts(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name,pageable).map(this::mapToResponse);
    }

    @Override
    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findByStockLessThan(threshold)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    public ProductResponse mapToResponse(Product product){
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .imageUrl(product.getImageUrl())
                .createdAt(product.getCreatedAt())
                .build();
    }



}
