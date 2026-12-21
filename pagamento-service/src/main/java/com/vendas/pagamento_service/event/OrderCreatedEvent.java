package com.vendas.pagamento_service.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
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
