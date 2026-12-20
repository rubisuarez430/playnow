package com.playnow.service;

import com.playnow.exception.BusinessRuleException;
import com.playnow.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the audit module.
 */
class AuditServiceTest {

    private AuditLogRepository auditLogRepository;
    private AuditService service;

    @BeforeEach
    void setUp() {
        auditLogRepository = mock(AuditLogRepository.class);
        service = new AuditService(auditLogRepository, mock(JdbcTemplate.class));
    }

    @Test
    @DisplayName("Filtering by an audited table queries only that table")
    void listByTable() {
        when(auditLogRepository.findByTableNameOrderByChangedAtDescIdDesc(eq("bids"), any())).thenReturn(List.of());

        assertEquals(List.of(), service.list("bids", 50, 0));
        verify(auditLogRepository).findByTableNameOrderByChangedAtDescIdDesc(eq("bids"), any());
    }

    @Test
    @DisplayName("Tables that are not audited are rejected")
    void listUnknownTable() {
        assertThrows(BusinessRuleException.class, () -> service.list("passwords", 50, 0));
    }

    @Test
    @DisplayName("The limit must be between 1 and 500")
    void listInvalidLimit() {
        assertThrows(BusinessRuleException.class, () -> service.list(null, 0, 0));
        assertThrows(BusinessRuleException.class, () -> service.list(null, 501, 0));
    }
}
