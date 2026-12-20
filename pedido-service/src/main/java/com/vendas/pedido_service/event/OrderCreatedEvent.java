package com.vendas.pedido_service.event;

import org.hibernate.cache.spi.support.AbstractReadWriteAccess;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        UUID userId,
        BigDecimal total,
        String currency,
        List<Item> items
) {

    public record Item(
            UUID productId,
            String productName,
            BigDecimal unitPrice,
            Integer quantity
    ){}
}
