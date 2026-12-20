package com.vendas.pedido_service.event;

import com.vendas.pedido_service.model.Order;
import com.vendas.pedido_service.model.OrderItem;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderEventPublisherTest {

    @Test
    void publishesOrderCreatedEventWithExpectedPayload() throws Exception {
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        JsonMapper jsonMapper = JsonMapper.builder().build();
        OrderEventPublisher publisher = new OrderEventPublisher(kafkaTemplate, jsonMapper);

        UUID orderId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID userId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID productId = UUID.fromString("33333333-3333-3333-3333-333333333333");
        OrderItem item = new OrderItem();
        item.setProductId(productId);
        item.setProductName("Cafe");
        item.setUnitPrice(new BigDecimal("12.50"));
        item.setQuantity(2);

        Order order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setTotal(new BigDecimal("25.00"));
        order.setItems(List.of(item));

        when(kafkaTemplate.send(
                eq(OrderEventPublisher.ORDER_CREATED_TOPIC),
                eq(orderId.toString()),
                anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        publisher.publishOrderCreated(order);

        String expectedPayload = jsonMapper.writeValueAsString(new OrderCreatedEvent(
                orderId,
                userId,
                new BigDecimal("25.00"),
                "BRL",
                List.of(new OrderCreatedEvent.Item(
                        productId,
                        "Cafe",
                        new BigDecimal("12.50"),
                        2))));
        verify(kafkaTemplate).send(
                OrderEventPublisher.ORDER_CREATED_TOPIC,
                orderId.toString(),
                expectedPayload);
    }
}
