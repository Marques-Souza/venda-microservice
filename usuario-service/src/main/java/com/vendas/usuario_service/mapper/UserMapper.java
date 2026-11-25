package com.vendas.usuario_service.mapper;

import com.vendas.usuario_service.dto.UserRequestDto;
import com.vendas.usuario_service.dto.UserResponseDto;
import com.vendas.usuario_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    User toEntity(UserRequestDto dto);

    UserResponseDto toResponse(User user);
}
