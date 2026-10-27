package com.vendas.cadastro_service.mapper;

import com.vendas.cadastro_service.dto.CategoryRequestDto;
import com.vendas.cadastro_service.dto.CategoryRequestUpdateDto;
import com.vendas.cadastro_service.dto.CategoryResponseDto;
import com.vendas.cadastro_service.model.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    Category toEntity(CategoryRequestDto dto);

    CategoryResponseDto toResponse(Category category);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CategoryRequestUpdateDto dto, @MappingTarget Category category);
}
