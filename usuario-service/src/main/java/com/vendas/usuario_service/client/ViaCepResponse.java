package com.vendas.usuario_service.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ViaCepResponse(

        String cep,
        String logradouro,
        String bairro,
        String localidade,
        String uf,
        boolean erro
) {
}
