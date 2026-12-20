package com.vendas.pedido_service.config;

import com.vendas.pedido_service.event.OrderEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderCreatedTopic(){
        return TopicBuilder.name(OrderEventPublisher.ORDER_CREATED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
