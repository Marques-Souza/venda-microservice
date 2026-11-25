package com.vendas.usuario_service.dto;

public record LoginResponseDto(

        String accessToken,
        String TokenType
) {
}
