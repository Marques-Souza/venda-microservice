package com.vendas.cadastro_service.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequestUpdateDto(

        @Size(max = 100, message = "Name must have a maximum of 100 characters")
        String name,

        @Size(max = 50, message = "Sku must have a maximum of 50 characters")
        String sku,

        @Size(max = 255, message = "Description must have a maximum of 255 characters")
        String description,

        @Positive(message = "Unit price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Unit price must have a maximum of 8 digits and 2 decimal places")
        BigDecimal unitPrice,

        UUID categoryId

) {
}
