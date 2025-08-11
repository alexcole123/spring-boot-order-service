package com.alex.orderservice.DTOs;
import java.util.List;

import com.alex.orderservice.model.OrderStatus;

public record OrderResponseDTO(
    Long orderId,
    String customerName,
    OrderStatus status,
    List<ItemResponseDTO> items,
    java.math.BigDecimal totalAmount,
    java.time.LocalDateTime orderDate
) {}