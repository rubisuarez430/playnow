package com.playnow.repository;

import com.playnow.model.AuditLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Read access to the audit_log table.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findAllByOrderByChangedAtDescIdDesc(Pageable page);

    List<AuditLog> findByTableNameOrderByChangedAtDescIdDesc(String tableName, Pageable page);

    long countByTableName(String tableName);
}
