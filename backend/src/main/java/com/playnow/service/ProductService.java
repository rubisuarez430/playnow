package com.playnow.service;

import com.playnow.dto.ProductRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ConflictException;
import com.playnow.exception.ForbiddenException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.AuctionStatus;
import com.playnow.model.Category;
import com.playnow.model.Product;
import com.playnow.model.User;
import com.playnow.repository.AuctionRepository;
import com.playnow.repository.ProductRepository;
import com.playnow.repository.UserRepository;
import com.playnow.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Product business logic: publish, list, update and delete (logical delete).
 */
@Service
public class ProductService {

    /** Image used when a product is published without an image URL. */
    public static final String DEFAULT_IMAGE = "https://playnow.local/img/no-image.png";

    private final ProductRepository productRepository;
    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;
    private final AuditTrail auditTrail;

    public ProductService(ProductRepository productRepository, AuctionRepository auctionRepository,
                          UserRepository userRepository, AuditTrail auditTrail) {
        this.productRepository = productRepository;
        this.auctionRepository = auctionRepository;
        this.userRepository = userRepository;
        this.auditTrail = auditTrail;
    }

    /** Lists the products that were not deleted, or the ones whose name contains the search text. */
    @Transactional(readOnly = true)
    public List<Product> list(String search) {
        if (search == null || search.isBlank()) {
            return productRepository.findByDeletedAtIsNullOrderByPublishedAtDesc();
        }
        return productRepository.findByDeletedAtIsNullAndNameContainingIgnoreCaseOrderByPublishedAtDesc(search.trim());
    }

    @Transactional(readOnly = true)
    public Product findById(Integer productId) {
        return productRepository.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + productId + "."));
    }

    @Transactional(readOnly = true)
    public boolean hasActiveAuction(Integer productId) {
        return auctionRepository.existsByProductIdAndStatus(productId, AuctionStatus.ACTIVE);
    }

    /** Publishes a product of the authenticated client. */
    @Transactional
    public Product create(ProductRequest request, Integer sellerId) {
        auditTrail.tag(sellerId, AuditTrail.SOURCE_API);
        Product product = new Product();
        copyData(request, product);
        product.setSeller(findSeller(sellerId));
        return productRepository.save(product);
    }

    /** Updates a product (owner or administrator). The price cannot change while it has an active auction. */
    @Transactional
    public Product update(Integer productId, ProductRequest request, AuthenticatedUser actor) {
        auditTrail.tag(actor.id(), AuditTrail.SOURCE_API);
        Product product = findById(productId);
        requireOwnerOrAdmin(product, actor);
        boolean priceChanges = product.getStartingPrice().compareTo(request.startingPrice()) != 0;
        if (priceChanges && hasActiveAuction(productId)) {
            throw new BusinessRuleException("startingPrice",
                    "No se puede cambiar el precio inicial porque el producto tiene una subasta activa.");
        }
        String currentImage = product.getImageUrl();
        copyData(request, product);
        boolean keepUploadedImage = (request.imageUrl() == null || request.imageUrl().isBlank())
                && currentImage != null && currentImage.startsWith("/api/");
        if (keepUploadedImage) {
            product.setImageUrl(currentImage);
        }
        return productRepository.save(product);
    }

    /**
     * Logical delete (owner or administrator): the product is hidden, but its finished auctions
     * and bids stay in the history. Not allowed while it has an active auction.
     */
    @Transactional
    public void delete(Integer productId, AuthenticatedUser actor) {
        auditTrail.tag(actor.id(), AuditTrail.SOURCE_API);
        Product product = findById(productId);
        requireOwnerOrAdmin(product, actor);
        if (hasActiveAuction(productId)) {
            throw new BusinessRuleException(null,
                    "No se puede eliminar \"" + product.getName() + "\" porque tiene una subasta activa.");
        }
        product.markDeleted();
        productRepository.save(product);
    }

    /** Sets the address of the uploaded image. */
    @Transactional
    public Product useUploadedImage(Integer productId, AuthenticatedUser actor) {
        auditTrail.tag(actor.id(), AuditTrail.SOURCE_API);
        Product product = findById(productId);
        requireOwnerOrAdmin(product, actor);
        product.setImageUrl("/api/products/" + productId + "/image");
        return productRepository.save(product);
    }

    /** Only the seller or an administrator can change a product. */
    public void requireOwnerOrAdmin(Product product, AuthenticatedUser actor) {
        if (!actor.isAdmin() && !product.getSeller().getId().equals(actor.id())) {
            throw new ForbiddenException("Solo el vendedor o un administrador pueden modificar este producto.");
        }
    }

    private User findSeller(Integer sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new BusinessRuleException(null, "El vendedor no existe."));
        if (seller.isBlocked()) {
            throw new BusinessRuleException(null, "El vendedor está bloqueado.");
        }
        if (seller.isAdmin()) {
            throw new ConflictException("Los administradores no publican productos.");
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
