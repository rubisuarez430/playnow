package com.playnow.service;

import com.playnow.exception.BusinessRuleException;
import com.playnow.model.AuditLog;
import com.playnow.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Reads the audit log written by the database triggers.
 */
@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private static final Set<String> AUDITED_TABLES = Set.of("users", "products", "auctions", "bids");
    private static final int MAX_LIMIT = 500;

    /** Audit rows older than this are moved to audit_log_archive. */
    static final int RETENTION_DAYS = 365;

    private final AuditLogRepository auditLogRepository;
    private final JdbcTemplate jdbcTemplate;

    public AuditService(AuditLogRepository auditLogRepository, JdbcTemplate jdbcTemplate) {
        this.auditLogRepository = auditLogRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Latest changes, optionally filtered by table. "page" starts at 0. */
    @Transactional(readOnly = true)
    public List<AuditLog> list(String table, int limit, int pageNumber) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new BusinessRuleException("limit", "El límite debe estar entre 1 y " + MAX_LIMIT + ".");
        }
        if (pageNumber < 0) {
            throw new BusinessRuleException("page", "La página debe ser 0 o mayor.");
        }
        PageRequest page = PageRequest.of(pageNumber, limit);
        if (table == null || table.isBlank()) {
            return auditLogRepository.findAllByOrderByChangedAtDescIdDesc(page);
        }
        if (!AUDITED_TABLES.contains(table)) {
            throw new BusinessRuleException("table", "La tabla debe ser users, products, auctions o bids.");
        }
        return auditLogRepository.findByTableNameOrderByChangedAtDescIdDesc(table, page);
    }

    /** Number of audit rows, optionally of one table (used for the X-Total-Count header). */
    @Transactional(readOnly = true)
    public long count(String table) {
        return table == null || table.isBlank() ? auditLogRepository.count() : auditLogRepository.countByTableName(table);
    }

    /** On the first day of every month at 3:00 a.m., archives the audit rows older than one year. */
    @Scheduled(cron = "0 0 3 1 * *", zone = "America/Bogota")
    public void archiveOldRows() {
        Integer moved = jdbcTemplate.queryForObject("SELECT fn_archive_audit_log(?)", Integer.class, RETENTION_DAYS);
        log.info("Auditoría: {} registros movidos al archivo histórico.", moved);
    }
}
