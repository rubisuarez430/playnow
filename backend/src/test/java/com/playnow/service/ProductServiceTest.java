package com.playnow.service;

import com.playnow.dto.ProductRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ForbiddenException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.AuctionStatus;
import com.playnow.model.Category;
import com.playnow.model.Product;
import com.playnow.model.Role;
import com.playnow.model.User;
import com.playnow.repository.AuctionRepository;
import com.playnow.repository.ProductRepository;
import com.playnow.repository.UserRepository;
import com.playnow.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the products module.
 */
class ProductServiceTest {

    private ProductRepository productRepository;
    private AuctionRepository auctionRepository;
    private ProductService service;
    private User seller;
    private final AuthenticatedUser owner = new AuthenticatedUser(2, Role.CLIENT, "Andrés");

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        auctionRepository = mock(AuctionRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        service = new ProductService(productRepository, auctionRepository, userRepository, mock(AuditTrail.class));
        seller = TestData.user(2, Role.CLIENT);
        when(userRepository.findById(2)).thenReturn(Optional.of(seller));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
    }

    private ProductRequest request(String price, String category) {
        return new ProductRequest("Guitarra acustica", "Guitarra con cuerdas nuevas y estuche.",
                new BigDecimal(price), null, category);
    }

    @Test
    @DisplayName("Publishing without image or category uses the default values")
    void createWithDefaults() {
        Product created = service.create(request("450000", null), 2);

        assertEquals("Guitarra acustica", created.getName());
        assertEquals(ProductService.DEFAULT_IMAGE, created.getImageUrl());
        assertEquals(Category.OTHER, created.getCategory());
        assertEquals(seller, created.getSeller());
    }

    @Test
    @DisplayName("Publishing with a category stores it")
    void createWithCategory() {
        assertEquals("art", service.create(request("450000", "art"), 2).getCategory());
    }

    @Test
    @DisplayName("A blocked seller cannot publish")
    void createWithBlockedSeller() {
        seller.setBlocked(true);

        assertThrows(BusinessRuleException.class, () -> service.create(request("450000", null), 2));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("The price of a product with an active auction cannot change")
    void updatePriceWithActiveAuction() {
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(TestData.product(1, seller, "450000")));
        when(auctionRepository.existsByProductIdAndStatus(1, AuctionStatus.ACTIVE)).thenReturn(true);

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.update(1, request("500000", null), owner));
        assertEquals("startingPrice", e.getField());
    }

    @Test
    @DisplayName("A product with an active auction cannot be deleted")
    void deleteWithActiveAuction() {
        Product product = TestData.product(1, seller, "450000");
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(product));
        when(auctionRepository.existsByProductIdAndStatus(1, AuctionStatus.ACTIVE)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.delete(1, owner));
        assertFalse(product.isDeleted());
    }

    @Test
    @DisplayName("Deleting a product without an active auction is a logical delete (history is kept)")
    void deleteWithoutAuction() {
        Product product = TestData.product(1, seller, "450000");
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(product));
        when(auctionRepository.existsByProductIdAndStatus(1, AuctionStatus.ACTIVE)).thenReturn(false);

        service.delete(1, owner);

        assertTrue(product.isDeleted());
        verify(productRepository, never()).delete(product);
    }

    @Test
    @DisplayName("Another client cannot change or delete a product (403)")
    void otherClientCannotChange() {
        Product product = TestData.product(1, seller, "450000");
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(product));
        AuthenticatedUser other = new AuthenticatedUser(3, Role.CLIENT, "Camila");

        assertThrows(ForbiddenException.class, () -> service.update(1, request("450000", null), other));
        assertThrows(ForbiddenException.class, () -> service.delete(1, other));
    }

    @Test
    @DisplayName("An administrator can delete any product")
    void adminCanDelete() {
        Product product = TestData.product(1, seller, "450000");
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(product));

        service.delete(1, new AuthenticatedUser(1, Role.ADMIN, "Laura"));

        assertTrue(product.isDeleted());
    }

    @Test
    @DisplayName("Looking up a missing product throws not found (404)")
    void findMissingProduct() {
        when(productRepository.findByIdAndDeletedAtIsNull(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99));
    }
}
