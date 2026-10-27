package com.vendas.cadastro_service.repository;

import com.vendas.cadastro_service.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, UUID id);

    Page<Product> findAllByActiveTrue(Pageable pageable);
    Page<Product> findByCategoryIdAndActiveTrue(UUID categoryId, Pageable pageable);
    @Query("""
        SELECT p
                FROM Product p
                WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%')))
                AND p.active = true
""")

    Page<Product> findBySearch(@Param("search") String search, Pageable pageable);
}
