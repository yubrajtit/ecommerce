package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.CartItemRequest;
import com.ecom.ecommrace.dto.response.CartItemResponse;
import com.ecom.ecommrace.dto.response.CartResponse;
import com.ecom.ecommrace.entity.Cart;
import com.ecom.ecommrace.entity.CartItem;
import com.ecom.ecommrace.entity.Product;
import com.ecom.ecommrace.entity.User;
import com.ecom.ecommrace.repository.CartRepository;
import com.ecom.ecommrace.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl   implements  CartService{

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserService userService;




    private Cart getOrCreateCart() {
        User user = userService.getCurrentUser();
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(user);
            newCart.setTotalAmount(BigDecimal.ZERO);
            return cartRepository.save(newCart);
        });
    }

    @Override
    @Transactional
    public CartResponse addToCart(CartItemRequest request) {
        Cart cart = getOrCreateCart();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(request.getProductId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + request.getQuantity();
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Insufficient stock for total quantity");
            }
            existingItem.setQuantity(newQuantity);
            existingItem.setPrice(product.getPrice());
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            newItem.setPrice(product.getPrice());
            cart.getItems().add(newItem);
        }

        updateCartTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse updateCartItem(Long productId, Integer quantity) {
        Cart cart = getOrCreateCart();
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            Product product = item.getProduct();
            if (product.getStock() < quantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
            }
            item.setQuantity(quantity);
        }

        updateCartTotal(cart);
        cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public void removeFromCart(Long productId) {
        Cart cart = getOrCreateCart();
        cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
        updateCartTotal(cart);
        cartRepository.save(cart);


    }

    @Override
    public CartResponse getCart() {
        Cart cart = getOrCreateCart();
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart() {
        Cart cart = getOrCreateCart();
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);

    }



    private CartResponse mapToResponse(Cart cart) {
        return CartResponse.builder()
                .cartId(cart.getId())
                .items(cart.getItems().stream()
                        .map(item -> CartItemResponse.builder()
                                .productId(item.getProduct().getId())
                                .productName(item.getProduct().getName())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .build())
                        .collect(Collectors.toList()))
                .totalAmount(cart.getTotalAmount())
                .build();
    }


    private void updateCartTotal(Cart cart) {
        BigDecimal total = cart.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalAmount(total);
    }
}
