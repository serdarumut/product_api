package com.serdo.product_api.repository;

import com.serdo.product_api.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    List<Product> findByNameContainingIgnoreCase(String name);

    @Query("select p from Product p left join fetch p.category")
    List<Product> findAllWithCategory();

    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);



}