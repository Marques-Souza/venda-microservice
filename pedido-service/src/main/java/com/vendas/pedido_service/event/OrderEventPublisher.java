package com.vendas.pedido_service.event;

import com.vendas.pedido_service.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    public static final String ORDER_CREATED_TOPIC = "order-created";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public void publishOrderCreated(Order order){
        try {
            List<OrderCreatedEvent.Item> items = order.getItems().stream()
                    .map(item -> new OrderCreatedEvent.Item(
                            item.getProductId(),
                            item.getProductName(),
                            item.getUnitPrice(),
                            item.getQuantity()))
                    .toList();

            OrderCreatedEvent event = new OrderCreatedEvent(
                    order.getId(), order.getUserId(), order.getTotal(), "BRL", items);

            String payload = jsonMapper.writeValueAsString(event);

            kafkaTemplate.send(ORDER_CREATED_TOPIC, order.getId().toString(), payload)
                    .whenComplete((result, ex) ->{
                        if (ex != null){
                            log.error("Failed to publish order-created for order {}",order.getId(), ex );
                        }
                    });

        }catch (Exception ex){
            log.error("Failed to publish order-created for order {}", order.getId(), ex);
        }
    }
}
