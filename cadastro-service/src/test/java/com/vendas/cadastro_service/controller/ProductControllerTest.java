package com.vendas.cadastro_service.controller;

import com.vendas.cadastro_service.dto.ProductRequestDto;
import com.vendas.cadastro_service.dto.ProductRequestUpdateDto;
import com.vendas.cadastro_service.dto.ProductResponseDto;
import com.vendas.cadastro_service.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private UUID id;
    private UUID categoryId;
    private ProductRequestDto requestDto;
    private ProductRequestUpdateDto updateDto;
    private ProductResponseDto responseDto;
    private MockMultipartFile file;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        requestDto = new ProductRequestDto(
                "Cafe", "CAF-001", "Cafe torrado", new BigDecimal("19.90"), categoryId);
        updateDto = new ProductRequestUpdateDto(
                "Cafe especial", null, null, new BigDecimal("24.90"), null);
        responseDto = new ProductResponseDto(
                id, "Cafe", "CAF-001", "Cafe torrado", new BigDecimal("19.90"),
                "https://images.example/cafe.jpg", true, null);
        file = new MockMultipartFile("file", "cafe.jpg", "image/jpeg", new byte[]{1, 2, 3});
    }

    @Test
    void shouldCreateProductAndReturnCreatedStatus() {
        when(productService.create(requestDto, file)).thenReturn(responseDto);

        var result = productController.create(requestDto, file);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(responseDto, result.getBody());
        verify(productService).create(requestDto, file);
    }

    @Test
    void shouldReturnProductById() {
        when(productService.findById(id)).thenReturn(responseDto);

        var result = productController.findById(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(responseDto, result.getBody());
        verify(productService).findById(id);
    }

    @Test
    void shouldReturnProductsUsingSearchAndPageable() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<ProductResponseDto> page = new PageImpl<>(List.of(responseDto), pageable, 1);
        when(productService.findAll("cafe", pageable)).thenReturn(page);

        var result = productController.findAll("cafe", pageable);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(page, result.getBody());
        verify(productService).findAll("cafe", pageable);
    }

    @Test
    void shouldReturnProductsByCategory() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<ProductResponseDto> page = new PageImpl<>(List.of(responseDto), pageable, 1);
        when(productService.findAllByCategoryId(categoryId, pageable)).thenReturn(page);

        var result = productController.findAllByCategoryId(categoryId, pageable);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(page, result.getBody());
        verify(productService).findAllByCategoryId(categoryId, pageable);
    }

    @Test
    void shouldUpdateProductAndReturnOkStatus() {
        when(productService.update(id, updateDto, file)).thenReturn(responseDto);

        var result = productController.update(id, updateDto, file);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(responseDto, result.getBody());
        verify(productService).update(id, updateDto, file);
    }

    @Test
    void shouldDeleteProductAndReturnOkStatus() {
        var result = productController.delete(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(productService).delete(id);
    }
}
