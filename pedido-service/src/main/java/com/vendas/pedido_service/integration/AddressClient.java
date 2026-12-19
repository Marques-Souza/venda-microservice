package com.vendas.pedido_service.integration;

import com.vendas.pedido_service.integration.dto.AddressResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class AddressClient {

    private final RestClient restClient;

    public AddressClient(@Value("${usuario.base-url}")String baseUrl){
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public Optional<AddressResponse> findMyAddress(String accessToken){
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/users/me/address")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(AddressResponse.class));
        }catch (HttpClientErrorException.NotFound ex){
            return Optional.empty();
        }
    }
}
