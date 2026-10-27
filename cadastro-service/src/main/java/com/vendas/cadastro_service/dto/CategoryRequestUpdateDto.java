package com.vendas.cadastro_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestUpdateDto(


        @Size(max = 150, message = "Name must have a maximum of 150 characters")
        String name,

        @Size(max = 250, message = "Description must have a maximum of 250 characters")
        String description

) {
}
