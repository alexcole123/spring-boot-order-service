package com.alex.orderservice.DTOs;
import java.math.BigDecimal;


public record ItemResponseDTO(
    String productId,
    String productName,
    int quantity,
    BigDecimal price,
    BigDecimal subtotal
) {}