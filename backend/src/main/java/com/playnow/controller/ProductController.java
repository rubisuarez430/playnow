package com.playnow.controller;

import com.playnow.dto.ApiResponses.ProductResponse;
import com.playnow.dto.ProductRequest;
import com.playnow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Product endpoints (CRUD).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products?search= - lists or searches products by name. */
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String search) {
        return productService.list(search).stream().map(ProductResponse::from).toList();
    }

    /** GET /api/products/{id} - returns one product. */
    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Integer id) {
        return ProductResponse.from(productService.findById(id));
    }

    /** POST /api/products - publishes a product. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productService.create(request));
    }

    /** PUT /api/products/{id} - updates a product. */
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productService.update(id, request));
    }

    /** DELETE /api/products/{id} - deletes a product without an active auction. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        productService.delete(id);
    }
}
