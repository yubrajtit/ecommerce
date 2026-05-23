package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.request.CartItemRequest;
import com.ecom.ecommrace.dto.response.CartResponse;

public interface CartService {
    CartResponse addToCart(CartItemRequest request);
    CartResponse updateCartItem(Long productId, Integer quantity);
    void removeFromCart(Long productId);
    CartResponse getCart();
    void clearCart();
}
