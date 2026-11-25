package com.vendas.usuario_service.dto;

import com.vendas.usuario_service.enums.Role;

import java.util.UUID;

public record UserResponseDto(

        UUID id,
        String email,
        Role role
) {
}
