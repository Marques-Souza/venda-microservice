package com.vendas.usuario_service.controller;

import com.vendas.usuario_service.dto.client.dto.ClientRequestDto;
import com.vendas.usuario_service.dto.client.dto.ClientRequestUpdateDto;
import com.vendas.usuario_service.dto.client.dto.ClientResponseDto;
import com.vendas.usuario_service.service.client.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users/me/client")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    public ResponseEntity<ClientResponseDto> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ClientRequestDto dto) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(userId, dto));
    }

    @PutMapping
    public ResponseEntity<ClientResponseDto> update(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ClientRequestUpdateDto dto) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(clientService.update(userId, dto));
    }

    @GetMapping
    public ResponseEntity<ClientResponseDto> me(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(clientService.findByUserId(userId));
    }
}
