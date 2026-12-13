package com.vendas.usuario_service.mapper.client.mapper;

import com.vendas.usuario_service.dto.client.dto.ClientRequestDto;
import com.vendas.usuario_service.dto.client.dto.ClientRequestUpdateDto;
import com.vendas.usuario_service.dto.client.dto.ClientResponseDto;
import com.vendas.usuario_service.entity.Client;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "cpf", source = "cpf")
    @Mapping(target = "phone", source = "phone")
    Client toEntity(ClientRequestDto dto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "cpf", source = "cpf")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "userId", source = "user.id")
    ClientResponseDto toResponse(Client client);

    @BeanMapping(
            ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "name", source = "name")
    @Mapping(target = "phone", source = "phone")
    void updateEntity(ClientRequestUpdateDto dto, @MappingTarget Client client);
}
