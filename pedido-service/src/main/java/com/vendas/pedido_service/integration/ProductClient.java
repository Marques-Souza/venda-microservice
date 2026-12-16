package com.vendas.pedido_service.integration;


import com.vendas.pedido_service.integration.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProductClient {


    private final RestClient restClient;

    public ProductClient(@Value("${cadastro.base-url}")String baseUrl){
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public Optional<ProductResponse> findById(UUID productId){
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductResponse.class));

        }catch (HttpClientErrorException.NotFound ex){
            return Optional.empty();
        }
    }
}

