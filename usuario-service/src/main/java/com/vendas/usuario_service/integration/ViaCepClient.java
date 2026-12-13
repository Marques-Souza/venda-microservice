package com.vendas.usuario_service.integration;


import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;



@Component
public class ViaCepClient {

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://viacep.com.br/ws")
            .build();

    public Optional<ViaCepResponse> findByZipCode(String zipCode){
        try {
           ViaCepResponse response = restClient.get()
                    .uri("/{zipCode}/json/", zipCode)
                    .retrieve()
                    .body(ViaCepResponse.class);

           if (response == null || Boolean.TRUE.equals(response.erro())){
               return Optional.empty();
           }
           return Optional.of(response);
        } catch (HttpClientErrorException.BadRequest ex){
            return Optional.empty();
        }
    }
}
