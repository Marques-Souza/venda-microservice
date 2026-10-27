package com.vendas.cadastro_service.service;

import com.vendas.cadastro_service.mapper.ProductMapper;
import com.vendas.cadastro_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ImageService imageService;
}
