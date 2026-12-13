package com.vendas.usuario_service.dto.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequestDto(


        @NotBlank(message = "Zip code is required")
        @Pattern(regexp = "\\d{8}", message = "Zip code must have exactly 8 digits")
        String zipCode,

        @NotBlank(message = "Number is required")
        @Size(max = 10, message = "Number must have at most 10 characters")
        String number,

        @Size(max = 100, message = "Complement must have at most 100 characters")
        String complement
) {
}
