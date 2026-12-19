package com.vendas.pedido_service.controller;

import com.vendas.pedido_service.dto.OrderResponseDto;
import com.vendas.pedido_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> create(@AuthenticationPrincipal Jwt jwt){
        OrderResponseDto response = orderService.createFromCart(userId(jwt), jwt.getTokenValue());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> findAll(@AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(orderService.findAll(userId(jwt)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> findById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id){
        return ResponseEntity.ok(orderService.findById(userId(jwt), id));
    }



    private UUID userId(Jwt jwt){
        return UUID.fromString(jwt.getSubject());
    }
}
