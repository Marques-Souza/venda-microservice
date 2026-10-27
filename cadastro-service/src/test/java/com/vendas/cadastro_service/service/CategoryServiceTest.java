package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.dto.CategoryRequestDto;
import com.vendas.cadastro_service.dto.CategoryRequestUpdateDto;
import com.vendas.cadastro_service.dto.CategoryResponseDto;
import com.vendas.cadastro_service.exception.CategoryAlreadyExistsException;
import com.vendas.cadastro_service.exception.CategoryNotFoundException;
import com.vendas.cadastro_service.mapper.CategoryMapper;
import com.vendas.cadastro_service.model.Category;
import com.vendas.cadastro_service.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryService categoryService;

    private UUID id;
    private CategoryRequestDto requestDto;
    private CategoryRequestUpdateDto updateDto;
    private Category category;
    private CategoryResponseDto responseDto;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        requestDto = new CategoryRequestDto("Mercearia", "Produtos de mercearia");
        updateDto = new CategoryRequestUpdateDto("Hortifruti", "Frutas e verduras");

        category = new Category();
        category.setId(id);
        category.setName("Mercearia");
        category.setDescription("Produtos de mercearia");
        category.setActive(true);

        responseDto = new CategoryResponseDto(id, "Mercearia", "Produtos de mercearia");
    }

    @Test
    void shouldThrowWhenCategoryNameAlreadyExists() {
        when(categoryRepository.existsByName(requestDto.name())).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> categoryService.create(requestDto));

        verify(categoryRepository, never()).save(any());
        verify(categoryMapper, never()).toEntity(any());
    }

    @Test
    void shouldCreateCategoryWhenNameIsAvailable() {
        when(categoryRepository.existsByName(requestDto.name())).thenReturn(false);
        when(categoryMapper.toEntity(requestDto)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        CategoryResponseDto result = categoryService.create(requestDto);

        assertEquals(responseDto, result);
        verify(categoryRepository).save(category);
        verify(categoryMapper).toEntity(requestDto);
    }

    @Test
    void shouldReturnCategoryWhenIdExists() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        assertEquals(responseDto, categoryService.findById(id));
    }

    @Test
    void shouldThrowNotFoundWhenFindingCategoryWithUnknownId() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.findById(id));

        verify(categoryMapper, never()).toResponse(any());
    }

    @Test
    void shouldReturnActiveCategoriesWhenSearchIsNull() {
        assertReturnsActiveCategories(null);
    }

    @Test
    void shouldReturnActiveCategoriesWhenSearchIsBlank() {
        assertReturnsActiveCategories("  ");
    }

    @Test
    void shouldReturnFilteredCategoriesWhenSearchIsProvided() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Category> categories = new PageImpl<>(List.of(category), pageable, 1);
        when(categoryRepository.findBySearch("merce", pageable)).thenReturn(categories);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        Page<CategoryResponseDto> result = categoryService.findAll("merce", pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(categoryRepository).findBySearch("merce", pageable);
        verify(categoryRepository, never()).findAllByActiveTrue(any());
    }

    @Test
    void shouldUpdateCategoryWhenNameIsAvailable() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(updateDto.name(), id)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(
                new CategoryResponseDto(id, updateDto.name(), updateDto.description()));

        CategoryResponseDto result = categoryService.update(id, updateDto);

        assertEquals(updateDto.name(), result.name());
        assertEquals(updateDto.description(), result.description());
        verify(categoryMapper).updateEntity(updateDto, category);
        verify(categoryRepository).save(category);
    }

    @Test
    void shouldNotCheckDuplicateNameWhenUpdateDoesNotContainName() {
        CategoryRequestUpdateDto updateWithoutName = new CategoryRequestUpdateDto(null, "Nova descrição");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        categoryService.update(id, updateWithoutName);

        verify(categoryRepository, never()).existsByNameAndIdNot(any(), any());
        verify(categoryMapper).updateEntity(updateWithoutName, category);
        verify(categoryRepository).save(category);
    }

    @Test
    void shouldThrowWhenUpdatingCategoryWithDuplicateName() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameAndIdNot(updateDto.name(), id)).thenReturn(true);

        assertThrows(CategoryAlreadyExistsException.class, () -> categoryService.update(id, updateDto));

        verify(categoryMapper, never()).updateEntity(any(), any());
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingUnknownCategory() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.update(id, updateDto));

        verify(categoryRepository, never()).existsByNameAndIdNot(any(), any());
        verify(categoryMapper, never()).updateEntity(any(), any());
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldDeactivateCategoryWhenDeleting() {
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);

        categoryService.delete(id);

        assertAll(
                () -> assertFalse(category.isActive()),
                () -> verify(categoryRepository).save(category)
        );
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownCategory() {
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> categoryService.delete(id));

        verify(categoryRepository, never()).save(any());
    }

    private void assertReturnsActiveCategories(String search) {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Category> categories = new PageImpl<>(List.of(category), pageable, 1);
        when(categoryRepository.findAllByActiveTrue(pageable)).thenReturn(categories);
        when(categoryMapper.toResponse(category)).thenReturn(responseDto);

        Page<CategoryResponseDto> result = categoryService.findAll(search, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        verify(categoryRepository).findAllByActiveTrue(pageable);
        verify(categoryRepository, never()).findBySearch(anyString(), any());
    }
}
