package com.ecom.ecommrace.repository;

import com.ecom.ecommrace.entity.Order;
import com.ecom.ecommrace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findByUserOrderByOrderDateDesc(User user);
}
