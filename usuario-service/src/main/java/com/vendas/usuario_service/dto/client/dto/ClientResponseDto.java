package com.vendas.usuario_service.dto.client.dto;

import java.util.UUID;

public record ClientResponseDto(
        UUID id,
        String name,
        String cpf,
        String phone,
        UUID userId
) {
}
