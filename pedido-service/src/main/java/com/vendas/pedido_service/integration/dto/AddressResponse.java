package com.vendas.pedido_service.integration.dto;

public record AddressResponse(

        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        String zipCode
) {
}
