package com.vendas.usuario_service.dto.client.dto;

public record AddressResponseDto(

        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        String zipCode
) {
}
