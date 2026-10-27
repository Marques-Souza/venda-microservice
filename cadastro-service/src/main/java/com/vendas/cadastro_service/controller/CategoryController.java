package com.vendas.cadastro_service.controller;

import com.vendas.cadastro_service.dto.CategoryRequestDto;
import com.vendas.cadastro_service.dto.CategoryResponseDto;
import com.vendas.cadastro_service.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponseDto> create ( @Valid @RequestBody CategoryRequestDto dto){
        CategoryResponseDto response = categoryService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> findById(@PathVariable UUID id){
        CategoryResponseDto response = categoryService.findById(id);
        return ResponseEntity.ok(response);
    }
}
