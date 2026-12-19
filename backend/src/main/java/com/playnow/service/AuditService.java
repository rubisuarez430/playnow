package com.playnow.service;

import com.playnow.exception.BusinessRuleException;
import com.playnow.model.AuditLog;
import com.playnow.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Reads the audit log written by the database triggers.
 */
@Service
public class AuditService {

    private static final Set<String> AUDITED_TABLES = Set.of("users", "products", "auctions", "bids");
    private static final int MAX_LIMIT = 500;

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /** Latest changes, optionally filtered by table. */
    @Transactional(readOnly = true)
    public List<AuditLog> list(String table, int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new BusinessRuleException("limit", "El límite debe estar entre 1 y " + MAX_LIMIT + ".");
        }
        PageRequest page = PageRequest.of(0, limit);
        if (table == null || table.isBlank()) {
            return auditLogRepository.findAllByOrderByChangedAtDescIdDesc(page);
        }
        if (!AUDITED_TABLES.contains(table)) {
            throw new BusinessRuleException("table", "La tabla debe ser users, products, auctions o bids.");
        }
        return auditLogRepository.findByTableNameOrderByChangedAtDescIdDesc(table, page);
    }
}
