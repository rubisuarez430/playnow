package com.playnow.controller;

import com.playnow.dto.ApiResponses.AuditLogResponse;
import com.playnow.dto.ApiResponses.AuctionSummaryResponse;
import com.playnow.service.AuditService;
import com.playnow.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Administrator endpoints: audit log and reports.
 */
@RestController
public class AuditController {

    private final AuditService auditService;
    private final ReportService reportService;

    public AuditController(AuditService auditService, ReportService reportService) {
        this.auditService = auditService;
        this.reportService = reportService;
    }

    /** GET /api/audit?table=&limit=100&page=0 - latest changes recorded by the database triggers. */
    @GetMapping("/api/audit")
    public List<AuditLogResponse> list(@RequestParam(required = false) String table,
                                       @RequestParam(defaultValue = "100") int limit,
                                       @RequestParam(defaultValue = "0") int page,
                                       HttpServletResponse response) {
        List<AuditLogResponse> items = auditService.list(table, limit, page).stream().map(AuditLogResponse::from).toList();
        response.setHeader("X-Total-Count", String.valueOf(auditService.count(table)));
        return items;
    }

    /** GET /api/admin/auction-summary - one row per auction from the view v_auction_summary. */
    @GetMapping("/api/admin/auction-summary")
    public List<AuctionSummaryResponse> auctionSummary() {
        return reportService.auctionSummary();
    }
}
