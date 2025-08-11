package com.alex.orderservice.controller;

import com.alex.orderservice.DTOs.OrderRequestDTO;
import com.alex.orderservice.DTOs.OrderResponseDTO;
import com.alex.orderservice.model.OrderStatus;
import com.alex.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// handle request and return Json
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;

    // Create a New Order
    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(
        @Valid @RequestBody OrderRequestDTO orderDTO  // "Take JSON from request body, validate it"
    ) {
        try {
            OrderResponseDTO response = orderService.createOrder(orderDTO);  // "Ask service to create order"
            return ResponseEntity.status(HttpStatus.CREATED).body(response);  // "Return Created"
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();  // "Return Bad Request if validation fails"
        }
    }

    // Get an Order by ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id) // Get order from service
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build()); // "Error "
    }

    //List All Orders
    @GetMapping
    public ResponseEntity<Page<OrderResponseDTO>> getAllOrders(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "orderDate") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        //filter orders by status
        Page<OrderResponseDTO> orders = orderService.getAllOrders(pageable);
        return ResponseEntity.ok(orders);
    }

    // List Orders by Status
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<OrderResponseDTO>> getOrdersByStatus(
        @PathVariable OrderStatus status, // "Get orders by status (PAID, CANCELLED, NEW)"
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "orderDate") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<OrderResponseDTO> orders = orderService.getOrdersByStatus(status, pageable);
        return ResponseEntity.ok(orders);
    }

    //Mark an Order as Paid
    @PutMapping("/{id}/pay")
    public ResponseEntity<OrderResponseDTO> markOrderAsPaid(@PathVariable Long id) {
        try {
            OrderResponseDTO response = orderService.markOrderAsPaid(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();  
            }
            return ResponseEntity.badRequest().build();  
        }
    }

    // Cancel an Order
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(@PathVariable Long id) {
        try {
            OrderResponseDTO response = orderService.cancelOrder(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();  
            }
            return ResponseEntity.badRequest().build();  
        }
    }
}