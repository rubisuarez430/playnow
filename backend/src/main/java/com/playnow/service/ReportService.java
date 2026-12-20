package com.playnow.service;

import com.playnow.dto.ApiResponses.AuctionSummaryResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Reports for the administrator, read from database views.
 */
@Service
public class ReportService {

    private final JdbcTemplate jdbcTemplate;

    public ReportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** One row per auction from the view v_auction_summary. */
    public List<AuctionSummaryResponse> auctionSummary() {
        return jdbcTemplate.query("""
                        SELECT auction_id, product_id, product_name, seller_name, status, start_date, end_date,
                               current_price, bid_count, highest_bid, winner_name, product_deleted
                          FROM v_auction_summary
                         ORDER BY auction_id""",
                (rs, i) -> new AuctionSummaryResponse(rs.getInt("auction_id"), rs.getInt("product_id"),
                        rs.getString("product_name"), rs.getString("seller_name"), rs.getString("status"),
                        rs.getTimestamp("start_date").toLocalDateTime(), rs.getTimestamp("end_date").toLocalDateTime(),
                        rs.getBigDecimal("current_price"), rs.getLong("bid_count"), rs.getBigDecimal("highest_bid"),
                        rs.getString("winner_name"), rs.getBoolean("product_deleted")));
    }
}
