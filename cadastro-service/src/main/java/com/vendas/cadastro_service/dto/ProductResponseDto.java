package com.vendas.cadastro_service.dto;

import com.vendas.cadastro_service.dto.summary.CategorySummaryDto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponseDto(

        UUID id,
        String name,
        String sku,
        String description,
        BigDecimal unitPrice,
        String imageUrl,
        boolean active,
        CategorySummaryDto category
) {
}
