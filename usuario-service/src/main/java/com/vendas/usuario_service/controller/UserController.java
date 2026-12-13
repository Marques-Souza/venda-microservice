package com.vendas.usuario_service.controller;

import com.vendas.usuario_service.dto.UserRequestDto;
import com.vendas.usuario_service.dto.UserResponseDto;
import com.vendas.usuario_service.dto.client.dto.AddressRequestDto;
import com.vendas.usuario_service.dto.client.dto.AddressResponseDto;
import com.vendas.usuario_service.service.UserService;
import com.vendas.usuario_service.service.client.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<UserResponseDto> create(@Valid @RequestBody UserRequestDto dto){
        UserResponseDto response = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> me(@AuthenticationPrincipal Jwt jwt){
        UUID id = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(userService.findById(id));
    }


    @PutMapping("/me/address")
    public ResponseEntity<AddressResponseDto> saveAddress(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddressRequestDto dto){
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(addressService.save(userId, dto));
    }

    @GetMapping("/me/address")
    public ResponseEntity<AddressResponseDto> myAddress(@AuthenticationPrincipal Jwt jwt){
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(addressService.findByUserId(userId));
    }

    }

