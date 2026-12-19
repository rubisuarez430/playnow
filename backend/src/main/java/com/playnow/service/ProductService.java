package com.playnow.service;

import com.playnow.dto.ProductRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.AuctionStatus;
import com.playnow.model.Category;
import com.playnow.model.Product;
import com.playnow.model.User;
import com.playnow.repository.AuctionRepository;
import com.playnow.repository.ProductRepository;
import com.playnow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Product business logic: publish, list, update and delete.
 */
@Service
public class ProductService {

    /** Image used when a product is published without an image URL. */
    public static final String DEFAULT_IMAGE = "https://playnow.local/img/no-image.png";

    private final ProductRepository productRepository;
    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository, AuctionRepository auctionRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.auctionRepository = auctionRepository;
        this.userRepository = userRepository;
    }

    /** Lists every product, or the ones whose name contains the search text. */
    @Transactional(readOnly = true)
    public List<Product> list(String search) {
        if (search == null || search.isBlank()) {
            return productRepository.findAllByOrderByPublishedAtDesc();
        }
        return productRepository.findByNameContainingIgnoreCaseOrderByPublishedAtDesc(search.trim());
    }

    @Transactional(readOnly = true)
    public Product findById(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + productId + "."));
    }

    @Transactional(readOnly = true)
    public boolean hasActiveAuction(Integer productId) {
        return auctionRepository.existsByProductIdAndStatus(productId, AuctionStatus.ACTIVE);
    }

    @Transactional
    public Product create(ProductRequest request) {
        Product product = new Product();
        copyData(request, product);
        product.setSeller(findSeller(request.sellerId()));
        return productRepository.save(product);
    }

    /** Updates a product. The starting price cannot change while it has an active auction. */
    @Transactional
    public Product update(Integer productId, ProductRequest request) {
        Product product = findById(productId);
        boolean priceChanges = product.getStartingPrice().compareTo(request.startingPrice()) != 0;
        if (priceChanges && hasActiveAuction(productId)) {
            throw new BusinessRuleException("startingPrice",
                    "No se puede cambiar el precio inicial porque el producto tiene una subasta activa.");
        }
        copyData(request, product);
        product.setSeller(findSeller(request.sellerId()));
        return productRepository.save(product);
    }

    /** Deletes a product that has no active auction. */
    @Transactional
    public void delete(Integer productId) {
        Product product = findById(productId);
        if (hasActiveAuction(productId)) {
            throw new BusinessRuleException(null,
                    "No se puede eliminar \"" + product.getName() + "\" porque tiene una subasta activa.");
        }
        productRepository.delete(product);
    }

    private User findSeller(Integer sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new BusinessRuleException("sellerId", "El vendedor seleccionado no existe."));
        if (seller.isBlocked()) {
            throw new BusinessRuleException("sellerId", "El vendedor seleccionado está bloqueado.");
        }
        return seller;
    }

    private void copyData(ProductRequest request, Product product) {
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setStartingPrice(request.startingPrice());
        boolean noImage = request.imageUrl() == null || request.imageUrl().isBlank();
        product.setImageUrl(noImage ? DEFAULT_IMAGE : request.imageUrl().trim());
        boolean noCategory = request.category() == null || request.category().isBlank();
        product.setCategory(noCategory ? Category.OTHER : request.category());
    }
}
