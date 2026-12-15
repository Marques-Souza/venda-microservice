package com.vendas.pedido_service.mapper;

import com.vendas.pedido_service.dto.CartItemResponseDto;
import com.vendas.pedido_service.dto.CartResponseDto;
import com.vendas.pedido_service.model.Cart;
import com.vendas.pedido_service.model.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "subtotal",
            expression = "java(item.getUnitPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))"
    )
    CartItemResponseDto toItemResponse(CartItem item);

    default CartResponseDto toResponse(Cart cart){
        List<CartItemResponseDto> items = cart.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponseDto::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponseDto(items, total);
    }
}
