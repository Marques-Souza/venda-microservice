package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.mapper.CategoryMapper;
import com.vendas.cadastro_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
}
