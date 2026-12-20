package com.playnow.controller;

import com.playnow.dto.ApiResponses.ProductResponse;
import com.playnow.dto.ProductRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.security.AuthenticatedUser;
import com.playnow.security.CurrentUser;
import com.playnow.service.ImageService;
import com.playnow.service.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/**
 * Product endpoints (CRUD and image).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ImageService imageService;
    private final CurrentUser currentUser;

    public ProductController(ProductService productService, ImageService imageService, CurrentUser currentUser) {
        this.productService = productService;
        this.imageService = imageService;
        this.currentUser = currentUser;
    }

    /** GET /api/products?search=&page=&size= - lists or searches products by name. */
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String search,
                                      @RequestParam(required = false) Integer page,
                                      @RequestParam(required = false) Integer size,
                                      HttpServletResponse response) {
        List<ProductResponse> all = productService.list(search).stream().map(ProductResponse::from).toList();
        return Pagination.apply(all, page, size, response);
    }

    /** GET /api/products/{id} - returns one product. */
    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Integer id) {
        return ProductResponse.from(productService.findById(id));
    }

    /** POST /api/products - publishes a product of the authenticated client. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productService.create(request, currentUser.require().id()));
    }

    /** PUT /api/products/{id} - updates a product (seller or administrator). */
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productService.update(id, request, currentUser.require()));
    }

    /** DELETE /api/products/{id} - logical delete of a product without an active auction. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        productService.delete(id, currentUser.require());
    }

    /** POST /api/products/{id}/image - uploads the product image (multipart field "image", max 2 MB). */
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse uploadImage(@PathVariable Integer id, @RequestPart("image") MultipartFile image) {
        AuthenticatedUser actor = currentUser.require();
        productService.requireOwnerOrAdmin(productService.findById(id), actor);
        try {
            imageService.save(id, image.getBytes());
        } catch (IOException e) {
            throw new BusinessRuleException("image", "No se pudo leer la imagen.");
        }
        return ProductResponse.from(productService.useUploadedImage(id, actor));
    }

    /** GET /api/products/{id}/image - returns the uploaded image. */
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> image(@PathVariable Integer id) {
        ImageService.StoredImage image = imageService.load(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .body(image.data());
    }
}
