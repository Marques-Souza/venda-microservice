package com.vendas.cadastro_service.mapper;

import com.vendas.cadastro_service.dto.ProductRequestDto;
import com.vendas.cadastro_service.dto.ProductRequestUpdateDto;
import com.vendas.cadastro_service.dto.ProductResponseDto;
import com.vendas.cadastro_service.model.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    Product toEntity(ProductRequestDto dto);

    ProductResponseDto toResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "imagePublicId", ignore = true)
    void updateEntity(ProductRequestUpdateDto dto, @MappingTarget Product product);
}
