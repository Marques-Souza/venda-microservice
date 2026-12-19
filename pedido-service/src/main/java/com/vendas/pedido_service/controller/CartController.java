package com.vendas.pedido_service.controller;

import com.vendas.pedido_service.dto.CartItemRequestDto;
import com.vendas.pedido_service.dto.CartItemResponseDto;
import com.vendas.pedido_service.dto.CartResponseDto;
import com.vendas.pedido_service.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponseDto> getCart(
            @AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(cartService.getCart(userId(jwt)));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDto> addItem(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CartItemRequestDto dto){
        return ResponseEntity.ok(cartService.addItem(userId(jwt), dto));
    }

    @DeleteMapping("/items/{productItem}")
    public ResponseEntity<CartResponseDto> removeItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID productId){
        return ResponseEntity.ok(cartService.removeItem(userId(jwt), productId));
    }



    private UUID userId(Jwt jwt){
        return UUID.fromString(jwt.getSubject());
    }
}
