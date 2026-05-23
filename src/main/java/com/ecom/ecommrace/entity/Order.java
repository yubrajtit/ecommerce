package com.ecom.ecommrace.entity;

import com.ecom.ecommrace.utils.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Data
@Table(name = "orders")
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @Column(unique = true)
    private String orderNumber;

    @Column(nullable = true)
    private BigDecimal totalAmount;

    private  LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ElementCollection
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_items"))
    @Column(name = "quantity")
    private Map<Product, Integer> items = new HashMap<>();


    protected void onCreate(){
        orderDate = LocalDateTime.now();
        if (status==null) status = OrderStatus.PENDING;
    }



}
