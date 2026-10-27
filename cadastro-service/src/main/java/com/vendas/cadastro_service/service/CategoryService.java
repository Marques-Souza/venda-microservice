package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.dto.CategoryRequestDto;
import com.vendas.cadastro_service.dto.CategoryResponseDto;
import com.vendas.cadastro_service.exception.ClientAlreadyExistsException;
import com.vendas.cadastro_service.mapper.CategoryMapper;
import com.vendas.cadastro_service.model.Category;
import com.vendas.cadastro_service.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponseDto create(CategoryRequestDto dto){
        if (categoryRepository.existsByName(dto.name())){
            throw new ClientAlreadyExistsException("Category already registered.");
        }
        Category category = categoryMapper.toEntity(dto);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }
}
