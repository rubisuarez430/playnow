package com.playnow.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Change recorded by the database trigger fn_audit_changes (table audit_log).
 * Read-only: the application never writes this table.
 */
@Entity
@Immutable
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @Column(name = "audit_id")
    private Long id;

    @Column(name = "table_name")
    private String tableName;

    @Column(name = "operation")
    private String operation;

    @Column(name = "record_id")
    private Integer recordId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "old_data")
    private Map<String, Object> oldData;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "new_data")
    private Map<String, Object> newData;

    @Column(name = "db_user")
    private String dbUser;

    @Column(name = "changed_at")
    private LocalDateTime changedAt;

    /** Application user who made the change (null for scheduled tasks and direct SQL). */
    @Column(name = "app_user_id")
    private Integer appUserId;

    /** Origin of the change: api, scheduler, seed or database. */
    @Column(name = "source")
    private String source;

    public Long getId() {
        return id;
    }

    public String getTableName() {
        return tableName;
    }

    public String getOperation() {
        return operation;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public Map<String, Object> getOldData() {
        return oldData;
    }

    public Map<String, Object> getNewData() {
        return newData;
    }

    public String getDbUser() {
        return dbUser;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public Integer getAppUserId() {
        return appUserId;
    }

    public String getSource() {
        return source;
    }
}
