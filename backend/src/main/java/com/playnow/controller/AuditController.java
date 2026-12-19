package com.playnow.controller;

import com.playnow.dto.ApiResponses.AuditLogResponse;
import com.playnow.service.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Audit log endpoint (administrator).
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /** GET /api/audit?table=&limit=100 - latest changes recorded by the database triggers. */
    @GetMapping
    public List<AuditLogResponse> list(@RequestParam(required = false) String table,
                                       @RequestParam(defaultValue = "100") int limit) {
        return auditService.list(table, limit).stream().map(AuditLogResponse::from).toList();
    }
}
