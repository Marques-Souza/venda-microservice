package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.dto.CategoryRequestDto;
import com.vendas.cadastro_service.dto.CategoryResponseDto;
import com.vendas.cadastro_service.exception.ClientAlreadyExistsException;
import com.vendas.cadastro_service.exception.ClientNotFoundException;
import com.vendas.cadastro_service.mapper.CategoryMapper;
import com.vendas.cadastro_service.model.Category;
import com.vendas.cadastro_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponseDto create(CategoryRequestDto dto) {
        if (categoryRepository.existsByName(dto.name())) {
            throw new ClientAlreadyExistsException("Category already registered.");
        }
        Category category = categoryMapper.toEntity(dto);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CategoryResponseDto findById(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException("Category not found."));
        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponseDto> findAll(String search, Pageable pageable){
        Page<Category> categories;
        if (search != null && !search.isBlank()){
            categories = categoryRepository.findBySearch(search, pageable);
        }else {
            categories = categoryRepository.findAllByActiveTrue(pageable);
        }
        return categories.map(categoryMapper::toResponse);
    }


}
