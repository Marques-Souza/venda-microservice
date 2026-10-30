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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ImageService imageService;

    @Transactional
    public ProductResponseDto create(ProductRequestDto dto, MultipartFile file){
        if (productRepository.existsBySku(dto.sku())){
            throw new ProductAlreadyExistsException("Product sku already registered");
        }
        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException("Category not found"));
        if (!category.isActive()){
            throw new CategoryInactiveException("Category is inactive");
        }
        Product product = productMapper.toEntity(dto);
        product.setCategory(category);
        ImageUploadResult image = imageService.store(file);
        product.setImageUrl(image.url());
        product.setImagePublicId(image.publicId());

        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }


    @Transactional(readOnly = true)
    public ProductResponseDto findById(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        return productMapper.toResponse(product);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponseDto> findAll(String search, Pageable pageable){
        Page<Product> products;

        if (search != null && !search.isBlank()){
            products = productRepository.findBySearch(search, pageable);
        }else{
            products = productRepository.findByActiveTrueAndCategoryActiveTrue(pageable);
        }
        return products.map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDto> findAllByCategoryId(UUID categoryId, Pageable pageable){
        return productRepository.findByCategoryIdAndActiveTrueAndCategoryActiveTrue(categoryId, pageable)
                .map(productMapper::toResponse);
    }

    @Transactional
    public ProductResponseDto update(UUID id, ProductRequestUpdateDto dto, MultipartFile file){
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        productMapper.updateEntity(dto, product);

        if (dto.categoryId() != null){
            Category category = categoryRepository.findById(dto.categoryId())
                    .filter(Category::isActive)
                    .orElseThrow(() -> new CategoryInactiveException("Category is inactive"));
            product.setCategory(category);
        }

        String oldImagePublicId = null;
        if (file != null && !file.isEmpty()){
            oldImagePublicId = product.getImagePublicId();

            ImageUploadResult image = imageService.store(file);
            product.setImageUrl(image.url());
            product.setImagePublicId(image.publicId());
        }

        Product saved = productRepository.save(product);

        if (oldImagePublicId != null){
            imageService.delete(oldImagePublicId);
        }

        return productMapper.toResponse(saved);

    }

    @Transactional
    public void delete(UUID id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.setActive(false);
        productRepository.save(product);
    }





}
