package com.ecom.ecommrace.service;

import com.ecom.ecommrace.dto.response.OrderResponse;
import com.ecom.ecommrace.entity.*;
import com.ecom.ecommrace.repository.CartRepository;
import com.ecom.ecommrace.repository.OrderRepository;
import com.ecom.ecommrace.repository.ProductRepository;
import com.ecom.ecommrace.utils.OrderStatus;
import com.ecom.ecommrace.utils.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;



@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private  final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserService userService;

    @Transactional
    @Override
    public OrderResponse createOrder() {
        User user = userService.getCurrentUser();
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        if (cart.getItems().isEmpty()){
            throw  new RuntimeException("Cannot create oder from empty cart");

        }

        // check stock availability

        for (CartItem item : cart.getItems()){
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()){
              throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
        }


        // create order
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.CONFIRMED);

        order.setOrderDate(LocalDateTime.now());





/// copy cart item to order and update stock

    for(CartItem item : cart.getItems()){
        order.getItems().put(item.getProduct(),item.getQuantity());



        // update product
        Product product = item.getProduct();
        product.setStock(product.getStock());
        productRepository.save(product);
    }

    Order savedOrder = orderRepository.save(order);


    // clear cart
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);
        
        return mapToResponse(savedOrder);





    }




    @Override
    public OrderResponse getOrder(Long orderId) {
       User user = userService.getCurrentUser();
       Order order = orderRepository.findById(orderId)
               .orElseThrow(() -> new RuntimeException("order not found"));

       // check if user owns the order or is admin

        if (!order.getUser().getId().equals(user.getId())&& user.getRole() != Role.ADMIN){
            throw  new RuntimeException("Access denied");
        }

        return  mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders() {
       User user = userService.getCurrentUser();
       return  orderRepository.findByUserOrderByOrderDateDesc(user)
               .stream()
               .map(this::mapToResponse)
               .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.valueOf(status.toLowerCase()));
        Order updated = orderRepository.save(order);
        return mapToResponse(updated);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
       return  orderRepository.findAll().stream()
               .map(this::mapToResponse)
               .collect(Collectors.toList());
    }

    private String generateOrderNumber(){
        return  "ORD-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();
    }


    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .items(order.getItems().entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> e.getKey().getName(),
                                java.util.Map.Entry::getValue
                        )))
                .build();

    }

}