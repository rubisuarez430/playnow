package com.playnow.repository;

import com.playnow.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Data access for the products table.
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {

    /** Products that were not deleted, newest first. */
    List<Product> findByDeletedAtIsNullOrderByPublishedAtDesc();

    /** Search by part of the name (uses the trigram index ix_products_name_trgm). */
    List<Product> findByDeletedAtIsNullAndNameContainingIgnoreCaseOrderByPublishedAtDesc(String name);

    Optional<Product> findByIdAndDeletedAtIsNull(Integer id);
}
