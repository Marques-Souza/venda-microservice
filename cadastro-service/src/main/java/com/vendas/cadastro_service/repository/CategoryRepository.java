package com.vendas.cadastro_service.repository;

import com.vendas.cadastro_service.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    boolean existsByName(String name);
    Page<Category> fundAllByActiveTrue(Pageable pageable);
    @Query("""
        SELECT c
        FROM Category c
        WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
    """)
    Page<Category> findBySearch(@Param("search") String search, Pageable pageable);
}
