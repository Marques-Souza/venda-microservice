package com.vendas.cadastro_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have a maximum of 100 characters")
        String name,

        @NotBlank(message = "SKU is required")
        @Size(max = 50, message = "SKU must have a maximum of 50 characters")
        String sku,

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must have a maximum of 255 characters")
        String description,

        @NotNull(message = "Unit price is required")
        @Positive(message = "Unit price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Unit price must have a maximum of 8 digits and 2 decimal places")
        BigDecimal unitPrice,

        @NotNull(message = "Category ID is required")
        UUID categoryId
) {
}
