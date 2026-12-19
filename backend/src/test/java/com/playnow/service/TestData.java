package com.playnow.service;

import com.playnow.model.Auction;
import com.playnow.model.AuctionStatus;
import com.playnow.model.Bid;
import com.playnow.model.Product;
import com.playnow.model.User;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Builds sample objects for the service unit tests.
 */
final class TestData {

    private TestData() {
    }

    /** Sets a private field (e.g. the id that the database normally generates). */
    static <T> T withField(T target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
            return target;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static User user(int id, String role) {
        User u = new User();
        u.setFirstName("User");
        u.setLastName("Test " + id);
        u.setEmail("user" + id + "@correo.com");
        u.setPasswordHash("hash-" + id);
        u.setBirthDate(LocalDate.of(2000, 1, 1));
        u.setRole(role);
        return withField(u, "id", id);
    }

    static Product product(int id, User seller, String price) {
        Product p = new Product();
        p.setName("Product " + id);
        p.setDescription("Sample product description");
        p.setStartingPrice(new BigDecimal(price));
        p.setImageUrl("https://playnow.local/img/p.png");
        p.setSeller(seller);
        return withField(p, "id", id);
    }

    /** Open auction: started an hour ago and ends in one day. */
    static Auction openAuction(int id, Product product, String currentPrice, String increment) {
        Auction a = new Auction();
        a.setProduct(product);
        a.setStartDate(LocalDateTime.now().minusHours(1));
        a.setEndDate(LocalDateTime.now().plusDays(1));
        a.setCurrentPrice(new BigDecimal(currentPrice));
        a.setMinIncrement(new BigDecimal(increment));
        a.setStatus(AuctionStatus.ACTIVE);
        return withField(a, "id", id);
    }

    static Bid bid(int id, Auction auction, User user, String amount) {
        Bid b = new Bid();
        b.setAuction(auction);
        b.setUser(user);
        b.setAmount(new BigDecimal(amount));
        return withField(b, "id", id);
    }
}
