package com.vendas.pedido_service.mapper;

import com.vendas.pedido_service.dto.OrderItemResponseDto;
import com.vendas.pedido_service.dto.OrderResponseDto;
import com.vendas.pedido_service.model.Order;
import com.vendas.pedido_service.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "subtotal", expression = "java(item.getUnitPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))")
    OrderItemResponseDto toItemResponse(OrderItem item);

    OrderResponseDto toResponse(Order order);

    List<OrderResponseDto> toResponseList(List<Order> orders);
}
