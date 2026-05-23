package com.ecom.ecommrace.repository;

import com.ecom.ecommrace.entity.Cart;
import com.ecom.ecommrace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
