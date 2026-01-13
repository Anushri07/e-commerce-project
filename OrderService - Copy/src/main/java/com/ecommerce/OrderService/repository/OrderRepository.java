package com.ecommerce.OrderService.repository;


import com.ecommerce.OrderService.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    // You can add custom query methods if needed, for example:
    // List<Order> findByUserId(String userId);
    // List<Order> findByStatus(String status);
}

