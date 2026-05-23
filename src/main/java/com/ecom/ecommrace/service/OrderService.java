package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder();
    OrderResponse getOrder(Long orderId);
    List<OrderResponse> getUserOrders();
    OrderResponse updateOrderStatus(Long orderId, String status);
    List<OrderResponse> getAllOrders();
}
