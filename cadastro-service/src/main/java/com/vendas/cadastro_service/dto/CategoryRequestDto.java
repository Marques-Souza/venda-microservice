package com.vendas.cadastro_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDto(

        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must have a maximum of 150 characters")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 250, message = "Description must have a maximum of 250 characters")
        String description
) {
}
