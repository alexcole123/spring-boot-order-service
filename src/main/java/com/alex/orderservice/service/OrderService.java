package com.alex.orderservice.service;

import com.alex.orderservice.DTOs.ItemRequestDTO;
import com.alex.orderservice.DTOs.ItemResponseDTO;
import com.alex.orderservice.DTOs.OrderRequestDTO;
import com.alex.orderservice.DTOs.OrderResponseDTO;
import com.alex.orderservice.model.Item;
import com.alex.orderservice.model.Order;
import com.alex.orderservice.model.OrderStatus;
import com.alex.orderservice.repository.OrderRepository;
import com.alex.orderservice.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service // Service layer for business logic
@Transactional // Ensures that all operations are transactional, if not successful, changes are rolled back
public class OrderService {
    
    @Autowired // Injecting OrderRepository to interact with the database
    private OrderRepository orderRepository;

    @Autowired // Injecting ProductRepository to interact with the product catalog
    private ProductRepository productRepository;

    // Create a New Order
    public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDTO) {
        // Validate request
        validateOrderRequest(orderRequestDTO);
        
        // Validate that all product IDs exist in catalog
        validateProductCatalog(orderRequestDTO.items());

        // Create Order object
        Order order = new Order();
        order.setCustomerName(orderRequestDTO.customerName());
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.NEW);  
        
        List<Item> items = orderRequestDTO.items().stream()
            .map(this::convertToItem)
            .collect(Collectors.toList());
        
        // Set order items and recalculate total
        order.setOrderItems(items);
        order.recalculateTotal();  
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        return convertToResponseDTO(savedOrder);
    }

    //Get an Order by ID
    public Optional<OrderResponseDTO> getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
            .map(this::convertToResponseDTO);
    }

    //List All Orders
    public Page<OrderResponseDTO> getAllOrders(Pageable pageable) {
        Page<Order> orderPage = orderRepository.findAll(pageable);
        return orderPage.map(this::convertToResponseDTO);
    }

    // List Orders by Status
    public Page<OrderResponseDTO> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        Page<Order> orderPage = orderRepository.findByOrderStatus(status, pageable);
        return orderPage.map(this::convertToResponseDTO);
    }

    // Mark an Order as Paid
    public OrderResponseDTO markOrderAsPaid(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        // Only NEW orders can be marked as PAID
        if (order.getOrderStatus() != OrderStatus.NEW) {
            throw new IllegalStateException("Cannot mark order as paid. Order status is: " + order.getOrderStatus());
        }
        
        order.markAsPaid();
        Order savedOrder = orderRepository.save(order);
        
        return convertToResponseDTO(savedOrder);
    }

    // Cancel an Order 
    public OrderResponseDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        // Only NEW orders can be cancelled
        if (order.getOrderStatus() != OrderStatus.NEW) {
            throw new IllegalStateException("Cannot cancel order. Order status is: " + order.getOrderStatus());
        }
        
        order.cancel();
        Order savedOrder = orderRepository.save(order);
        
        return convertToResponseDTO(savedOrder);
    }

    
    private void validateOrderRequest(OrderRequestDTO orderRequestDTO) {
        if (orderRequestDTO.customerName() == null || orderRequestDTO.customerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        
        if (orderRequestDTO.items() == null || orderRequestDTO.items().isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        
 
        for (ItemRequestDTO item : orderRequestDTO.items()) {
            if (item.quantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be greater than 0");
            }
            if (item.price().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Item price must be positive");
            }
        }
    }

    //Product Catalog Validation
    private void validateProductCatalog(List<ItemRequestDTO> items) {
        for (ItemRequestDTO item : items) {
            boolean productExists = productRepository.existsById(item.productId());
            if (!productExists) {
                throw new IllegalArgumentException("Product not found with ID: " + item.productId());
            }
        }
    }

    private Item convertToItem(ItemRequestDTO itemRequestDTO) {
        return new Item( itemRequestDTO.productId(), itemRequestDTO.productName(), itemRequestDTO.quantity(), itemRequestDTO.price()
        );
    }

    private OrderResponseDTO convertToResponseDTO(Order order) {
        List<ItemResponseDTO> itemDTOs = order.getOrderItems().stream()
            .map(this::convertToItemResponseDTO)
            .collect(Collectors.toList());

        return new OrderResponseDTO( order.getOrderId(), order.getCustomerName(),order.getOrderStatus(), itemDTOs, order.getTotalAmount(),
            order.getOrderDate());
    }

    private ItemResponseDTO convertToItemResponseDTO(Item item) {
        return new ItemResponseDTO( item.getProductId(), item.getProductName(), item.getQuantity(), item.getPrice(), item.getSubtotal());
    }
}