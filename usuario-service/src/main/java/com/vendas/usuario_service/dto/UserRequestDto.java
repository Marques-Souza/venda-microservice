package com.vendas.usuario_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDto(


        @NotBlank(message = "Email is required")
        @Email(message = "Email format invalid")
        @Size(max = 150, message = "Email must have a maximum of 150 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must have between 8 and 72 characters")
        String password
) {
}
