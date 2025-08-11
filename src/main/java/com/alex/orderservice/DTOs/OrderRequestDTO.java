
package com.alex.orderservice.DTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;


public record OrderRequestDTO(
    @NotBlank(message = "Customer name cannot be blank")
    String customerName,
    
    @NotNull(message = "Items list cannot be null")
    @Size(min = 1, message = "At least one item is required")
    List<@Valid ItemRequestDTO> items
) {}
