package com.vendas.pedido_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponseDto(

        UUID productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}
