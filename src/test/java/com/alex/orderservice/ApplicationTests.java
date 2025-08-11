package com.alex.orderservice;

import com.alex.orderservice.DTOs.ItemRequestDTO;
import com.alex.orderservice.DTOs.OrderRequestDTO;
import com.alex.orderservice.DTOs.OrderResponseDTO;
import com.alex.orderservice.model.OrderStatus;
import com.alex.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Test
    void testCreateOrder() {
        ItemRequestDTO item = new ItemRequestDTO(
            "LAPTOP001", 
            "Gaming Laptop", 
            2, 
            new BigDecimal("999.99")
        );
        
        OrderRequestDTO orderRequest = new OrderRequestDTO(
            "John Doe",
            List.of(item)
        );
        
        OrderResponseDTO response = orderService.createOrder(orderRequest);
        
        assertNotNull(response);
        assertEquals("John Doe", response.customerName());
        assertEquals(OrderStatus.NEW, response.status());
        assertEquals(new BigDecimal("1999.98"), response.totalAmount()); // 2 * 999.99
        assertEquals(1, response.items().size());
    }

    @Test
    void testRetrieveOrderById() {
        ItemRequestDTO item = new ItemRequestDTO("MOUSE001", "Wireless Mouse", 1, new BigDecimal("79.99"));
        OrderRequestDTO orderRequest = new OrderRequestDTO("Jane Smith", List.of(item));
        OrderResponseDTO created = orderService.createOrder(orderRequest);
        
        Optional<OrderResponseDTO> retrieved = orderService.getOrderById(created.orderId());
        
        assertTrue(retrieved.isPresent());
        assertEquals("Jane Smith", retrieved.get().customerName());
        assertEquals(OrderStatus.NEW, retrieved.get().status());
    }

    @Test
    void testMarkOrderAsPaid() {
        ItemRequestDTO item = new ItemRequestDTO("KEYBOARD001", "Mechanical Keyboard", 1, new BigDecimal("149.99"));
        OrderRequestDTO orderRequest = new OrderRequestDTO("Bob Johnson", List.of(item));
        OrderResponseDTO created = orderService.createOrder(orderRequest);
        
        OrderResponseDTO paid = orderService.markOrderAsPaid(created.orderId());
        
        assertEquals(OrderStatus.PAID, paid.status());
    }

    @Test
    void testCancelOrder() {
        ItemRequestDTO item = new ItemRequestDTO("MONITOR001", "4K Monitor", 1, new BigDecimal("599.99"));
        OrderRequestDTO orderRequest = new OrderRequestDTO("Alice Brown", List.of(item));
        OrderResponseDTO created = orderService.createOrder(orderRequest);
        
        OrderResponseDTO cancelled = orderService.cancelOrder(created.orderId());
        
        assertEquals(OrderStatus.CANCELLED, cancelled.status());
    }

    @Test
    void testCannotPayAlreadyPaidOrder() {
        ItemRequestDTO item = new ItemRequestDTO("HEADSET001", "Gaming Headset", 1, new BigDecimal("199.99"));
        OrderRequestDTO orderRequest = new OrderRequestDTO("Charlie Wilson", List.of(item));
        OrderResponseDTO created = orderService.createOrder(orderRequest);
        
        orderService.markOrderAsPaid(created.orderId());
        
        assertThrows(IllegalStateException.class, () -> {
            orderService.markOrderAsPaid(created.orderId());
        });
    }

    @Test
    void testCannotCancelPaidOrder() {
        ItemRequestDTO item = new ItemRequestDTO("LAPTOP001", "Gaming Laptop", 1, new BigDecimal("1999.99"));
        OrderRequestDTO orderRequest = new OrderRequestDTO("David Lee", List.of(item));
        OrderResponseDTO created = orderService.createOrder(orderRequest);
        
        orderService.markOrderAsPaid(created.orderId());
        
        assertThrows(IllegalStateException.class, () -> {
            orderService.cancelOrder(created.orderId());
        });
    }
    // Product Catalog Validation
    @Test
    void testProductCatalogValidation() {
        
        ItemRequestDTO invalidItem = new ItemRequestDTO(
            "INVALID001", 
            "Non-existent Product", 
            1, 
            new BigDecimal("100.00")
        );
        
        OrderRequestDTO orderRequest = new OrderRequestDTO("Test User", List.of(invalidItem));
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(orderRequest);
        });
    }
    //Test for order validation checking if the order has at least one item and that item has a positive quantity and price
    @Test
    void testOrderValidation() {
        OrderRequestDTO emptyOrder = new OrderRequestDTO("Test User", List.of());
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(emptyOrder);
        });
        
        ItemRequestDTO invalidQuantityItem = new ItemRequestDTO("LAPTOP001", "Gaming Laptop", 0, new BigDecimal("999.99"));
        OrderRequestDTO invalidQuantityOrder = new OrderRequestDTO("Test User", List.of(invalidQuantityItem));
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(invalidQuantityOrder);
        });
        
        ItemRequestDTO invalidPriceItem = new ItemRequestDTO("LAPTOP001", "Gaming Laptop", 1, new BigDecimal("-10.00"));
        OrderRequestDTO invalidPriceOrder = new OrderRequestDTO("Test User", List.of(invalidPriceItem));
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(invalidPriceOrder);
        });
    }
}