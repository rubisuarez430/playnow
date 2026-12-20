package com.playnow.controller;

import com.playnow.exception.BusinessRuleException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Unit tests of the optional pagination of the list endpoints.
 */
class PaginationTest {

    private final List<Integer> items = List.of(1, 2, 3, 4, 5);

    @Test
    @DisplayName("Without page the whole list is returned and the total goes in X-Total-Count")
    void wholeList() {
        HttpServletResponse response = mock(HttpServletResponse.class);

        assertEquals(items, Pagination.apply(items, null, null, response));
        verify(response).setHeader("X-Total-Count", "5");
    }

    @Test
    @DisplayName("Pages are cut by size, the last one can be shorter")
    void pages() {
        HttpServletResponse response = mock(HttpServletResponse.class);

        assertEquals(List.of(1, 2), Pagination.apply(items, 0, 2, response));
        assertEquals(List.of(5), Pagination.apply(items, 2, 2, response));
        assertEquals(List.of(), Pagination.apply(items, 9, 2, response));
    }

    @Test
    @DisplayName("Invalid page or size is rejected")
    void invalid() {
        HttpServletResponse response = mock(HttpServletResponse.class);

        assertThrows(BusinessRuleException.class, () -> Pagination.apply(items, -1, 2, response));
        assertThrows(BusinessRuleException.class, () -> Pagination.apply(items, 0, 500, response));
    }
}
