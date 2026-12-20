package com.playnow.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

/**
 * Tells the database which application user makes the current change, so the audit
 * trigger can record it (columns audit_log.app_user_id and audit_log.source).
 * The values only live until the end of the current transaction.
 */
@Component
public class AuditTrail {

    public static final String SOURCE_API = "api";
    public static final String SOURCE_SCHEDULER = "scheduler";

    @PersistenceContext
    private EntityManager entityManager;

    /** Must be called inside a write transaction, before the changes are flushed. */
    public void tag(Integer userId, String source) {
        entityManager.createNativeQuery(
                        "SELECT set_config('playnow.user_id', :user, true), set_config('playnow.source', :source, true)")
                .setParameter("user", userId == null ? "" : String.valueOf(userId))
                .setParameter("source", source)
                .getSingleResult();
    }
}
