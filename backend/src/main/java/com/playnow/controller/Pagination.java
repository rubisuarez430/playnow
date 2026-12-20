package com.playnow.controller;

import com.playnow.exception.BusinessRuleException;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * Optional pagination for list endpoints: ?page=0&size=12.
 * Without "page" the whole list is returned. The total is sent in the header X-Total-Count.
 */
final class Pagination {

    static final int MAX_SIZE = 100;

    private Pagination() {
    }

    static <T> List<T> apply(List<T> items, Integer page, Integer size, HttpServletResponse response) {
        response.setHeader("X-Total-Count", String.valueOf(items.size()));
        if (page == null) {
            return items;
        }
        int pageSize = size == null ? 20 : size;
        if (page < 0 || pageSize < 1 || pageSize > MAX_SIZE) {
            throw new BusinessRuleException("page", "La página debe ser 0 o mayor y el tamaño entre 1 y " + MAX_SIZE + ".");
        }
        int from = Math.min(page * pageSize, items.size());
        int to = Math.min(from + pageSize, items.size());
        return items.subList(from, to);
    }
}
