package com.playnow.model;

import java.util.Set;

/**
 * Allowed product categories (products.category).
 */
public final class Category {

    public static final String OTHER = "other";
    public static final Set<String> VALUES =
            Set.of("sports", "technology", "collectibles", "home", "fashion", "art", OTHER);

    private Category() {
    }
}
