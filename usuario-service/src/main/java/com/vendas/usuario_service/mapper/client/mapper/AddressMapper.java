package com.vendas.usuario_service.mapper.client.mapper;


import com.vendas.usuario_service.dto.client.dto.AddressRequestDto;
import com.vendas.usuario_service.dto.client.dto.AddressResponseDto;
import com.vendas.usuario_service.entity.Address;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "zipCode", source = "zipCode")
    @Mapping(target = "number", source = "number")
    @Mapping(target = "complement", source = "complement")
    Address toEntity(AddressRequestDto dto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "zipCode", source = "zipCode")
    @Mapping(target = "number", source = "number")
    @Mapping(target = "complement", source = "complement")
    void updateEntity(AddressRequestDto dto, @MappingTarget Address address);

    AddressResponseDto toResponse(Address address);
}
