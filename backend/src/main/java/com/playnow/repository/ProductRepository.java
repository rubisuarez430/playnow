package com.playnow.repository;

import com.playnow.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data access for the products table.
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findAllByOrderByPublishedAtDesc();

    List<Product> findByNameContainingIgnoreCaseOrderByPublishedAtDesc(String name);
}
