package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.dto.ImageUploadResult;
import com.vendas.cadastro_service.dto.ProductRequestDto;
import com.vendas.cadastro_service.dto.ProductRequestUpdateDto;
import com.vendas.cadastro_service.dto.ProductResponseDto;
import com.vendas.cadastro_service.exception.CategoryInactiveException;
import com.vendas.cadastro_service.exception.CategoryNotFoundException;
import com.vendas.cadastro_service.exception.ProductAlreadyExistsException;
import com.vendas.cadastro_service.exception.ProductNotFoundException;
import com.vendas.cadastro_service.mapper.ProductMapper;
import com.vendas.cadastro_service.model.Category;
import com.vendas.cadastro_service.model.Product;
import com.vendas.cadastro_service.repository.CategoryRepository;
import com.vendas.cadastro_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private ProductService productService;

    private UUID id;
    private UUID categoryId;
    private ProductRequestDto requestDto;
    private ProductRequestUpdateDto updateDto;
    private Category category;
    private Product product;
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

        category = new Category();
        category.setId(categoryId);
        category.setName("Mercearia");
        category.setDescription("Produtos de mercearia");
        category.setActive(true);

        product = new Product();
        product.setId(id);
        product.setName("Cafe");
        product.setSku("CAF-001");
        product.setDescription("Cafe torrado");
        product.setUnitPrice(new BigDecimal("19.90"));
        product.setImageUrl("https://images.example/cafe.jpg");
        product.setImagePublicId("products/cafe");
        product.setCategory(category);
        product.setActive(true);

        responseDto = new ProductResponseDto(
                id, "Cafe", "CAF-001", "Cafe torrado", new BigDecimal("19.90"),
                "https://images.example/cafe.jpg", true, null);
        file = new MockMultipartFile("file", "cafe.jpg", "image/jpeg", new byte[]{1, 2, 3});
    }

    @Test
    void shouldThrowWhenSkuAlreadyExists() {
        when(productRepository.existsBySku(requestDto.sku())).thenReturn(true);

        assertThrows(ProductAlreadyExistsException.class, () -> productService.create(requestDto, file));

        verify(categoryRepository, never()).findById(any());
        verify(productRepository, never()).save(any());
        verify(productMapper, never()).toEntity(any());
        verify(imageService, never()).store(any());
    }

    @Test
    void shouldThrowNotFoundWhenCreatingProductWithUnknownCategory() {
        when(productRepository.existsBySku(requestDto.sku())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> productService.create(requestDto, file));

        verify(productRepository, never()).save(any());
        verify(imageService, never()).store(any());
    }

    @Test
    void shouldThrowWhenCreatingProductWithInactiveCategory() {
        category.setActive(false);
        when(productRepository.existsBySku(requestDto.sku())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        assertThrows(CategoryInactiveException.class, () -> productService.create(requestDto, file));

        verify(productMapper, never()).toEntity(any());
        verify(imageService, never()).store(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldCreateProductWhenSkuIsAvailableAndCategoryIsActive() {
        ImageUploadResult image = new ImageUploadResult(
                "https://images.example/cafe.jpg", "products/cafe");
        when(productRepository.existsBySku(requestDto.sku())).thenReturn(false);
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(productMapper.toEntity(requestDto)).thenReturn(product);
        when(imageService.store(file)).thenReturn(image);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.create(requestDto, file);

        assertEquals(responseDto, result);
        assertEquals(category, product.getCategory());
        assertEquals(image.url(), product.getImageUrl());
        assertEquals(image.publicId(), product.getImagePublicId());
        verify(productRepository).save(product);
    }

    @Test
    void shouldReturnProductWhenIdExists() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        assertEquals(responseDto, productService.findById(id));
    }

    @Test
    void shouldThrowNotFoundWhenFindingProductWithUnknownId() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(id));

        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void shouldReturnActiveProductsWhenSearchIsNull() {
        assertReturnsActiveProducts(null);
    }

    @Test
    void shouldReturnActiveProductsWhenSearchIsBlank() {
        assertReturnsActiveProducts("  ");
    }

    @Test
    void shouldReturnFilteredProductsWhenSearchIsProvided() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findBySearch("cafe", pageable)).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        Page<ProductResponseDto> result = productService.findAll("cafe", pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(productRepository).findBySearch("cafe", pageable);
        verify(productRepository, never()).findByActiveTrueAndCategoryActiveTrue(any());
    }

    @Test
    void shouldReturnProductsByCategory() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findByCategoryIdAndActiveTrueAndCategoryActiveTrue(categoryId, pageable))
                .thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        Page<ProductResponseDto> result = productService.findAllByCategoryId(categoryId, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(productRepository).findByCategoryIdAndActiveTrueAndCategoryActiveTrue(categoryId, pageable);
    }

    @Test
    void shouldUpdateProductAndReplaceImageWhenFileIsProvided() {
        UUID updatedCategoryId = UUID.randomUUID();
        Category updatedCategory = new Category();
        updatedCategory.setId(updatedCategoryId);
        updatedCategory.setActive(true);
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(
                "Cafe especial", null, null, new BigDecimal("24.90"), updatedCategoryId);
        ImageUploadResult image = new ImageUploadResult(
                "https://images.example/cafe-special.jpg", "products/cafe-special");
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(updatedCategoryId)).thenReturn(Optional.of(updatedCategory));
        when(imageService.store(file)).thenReturn(image);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.update(id, updateWithCategory, file);

        assertEquals(responseDto, result);
        assertEquals(updatedCategory, product.getCategory());
        assertEquals(image.url(), product.getImageUrl());
        assertEquals(image.publicId(), product.getImagePublicId());
        verify(productMapper).updateEntity(updateWithCategory, product);
        verify(imageService).delete("products/cafe");
        verify(productRepository).save(product);
    }

    @Test
    void shouldUpdateProductWithoutReplacingImageWhenFileIsAbsent() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        ProductResponseDto result = productService.update(id, updateDto, null);

        assertEquals(responseDto, result);
        verify(productMapper).updateEntity(updateDto, product);
        verify(imageService, never()).store(any());
        verify(imageService, never()).delete(anyString());
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingInactiveProduct() {
        product.setActive(false);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        assertThrows(ProductNotFoundException.class, () -> productService.update(id, updateDto, null));

        verify(productMapper, never()).updateEntity(any(), any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingUnknownProduct() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.update(id, updateDto, null));

        verify(productMapper, never()).updateEntity(any(), any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUpdatingProductWithInactiveCategory() {
        UUID updatedCategoryId = UUID.randomUUID();
        Category inactiveCategory = new Category();
        inactiveCategory.setId(updatedCategoryId);
        inactiveCategory.setActive(false);
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(
                null, null, null, null, updatedCategoryId);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(updatedCategoryId)).thenReturn(Optional.of(inactiveCategory));

        assertThrows(CategoryInactiveException.class,
                () -> productService.update(id, updateWithCategory, null));

        verify(productRepository, never()).save(any());
        verify(imageService, never()).store(any());
    }

    @Test
    void shouldThrowWhenUpdatingProductWithUnknownCategory() {
        UUID updatedCategoryId = UUID.randomUUID();
        ProductRequestUpdateDto updateWithCategory = new ProductRequestUpdateDto(
                null, null, null, null, updatedCategoryId);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(updatedCategoryId)).thenReturn(Optional.empty());

        assertThrows(CategoryInactiveException.class,
                () -> productService.update(id, updateWithCategory, null));

        verify(productRepository, never()).save(any());
        verify(imageService, never()).store(any());
    }

    @Test
    void shouldDeactivateProductWhenDeleting() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.delete(id);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownProduct() {
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.delete(id));

        verify(productRepository, never()).save(any());
    }

    private void assertReturnsActiveProducts(String search) {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> products = new PageImpl<>(List.of(product), pageable, 1);
        when(productRepository.findByActiveTrueAndCategoryActiveTrue(pageable)).thenReturn(products);
        when(productMapper.toResponse(product)).thenReturn(responseDto);

        Page<ProductResponseDto> result = productService.findAll(search, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(productRepository).findByActiveTrueAndCategoryActiveTrue(pageable);
        verify(productRepository, never()).findBySearch(anyString(), any());
    }
}
