package com.alex.orderservice.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.alex.orderservice.model.Order;
import com.alex.orderservice.model.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    
    Page<Order> findByOrderStatus(OrderStatus status, Pageable pageable);
    

    List<Order> findByOrderStatus(OrderStatus status);
}