package com.alex.orderservice.DTOs;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;


public record ItemRequestDTO(
    @NotBlank(message = "Product ID cannot be blank")
    String productId,  
    
    @NotBlank(message = "Product name cannot be blank") 
    String productName,
    
    @Positive(message = "Quantity must be positive")
    int quantity,
    
    @DecimalMin(value = "0.01", message = "Price must be positive")
    BigDecimal price  
) {}
