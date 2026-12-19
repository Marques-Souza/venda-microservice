package com.vendas.pedido_service.dto;

import com.vendas.pedido_service.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponseDto(

        UUID id,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt,
        List<OrderItemResponseDto> items
) {
}
