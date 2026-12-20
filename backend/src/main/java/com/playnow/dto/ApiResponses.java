package com.playnow.dto;

import com.playnow.model.AiSuggestion;
import com.playnow.model.Auction;
import com.playnow.model.AuditLog;
import com.playnow.model.Bid;
import com.playnow.model.Notification;
import com.playnow.model.Product;
import com.playnow.model.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * JSON objects returned by the API. They are used instead of the entities
 * so private data (such as the password hash) is never exposed.
 */
public final class ApiResponses {

    private ApiResponses() {
    }

    /** Public data of a user. */
    public record UserResponse(Integer userId, String firstName, String lastName, String email,
                               LocalDate birthDate, String role, boolean blocked, LocalDateTime createdAt) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
                    u.getBirthDate(), u.getRole(), u.isBlocked(), u.getCreatedAt());
        }
    }

    /** User summary nested in other objects. */
    public record UserSummary(Integer userId, String fullName) {
        public static UserSummary from(User u) {
            return u == null ? null : new UserSummary(u.getId(), u.getFullName());
        }
    }

    /** Successful login: the token must be sent in the header "Authorization: Bearer ...". */
    public record LoginResponse(boolean success, String message, String token, Instant expiresAt,
                                UserResponse user) {
    }

    /** Public figures shown on the home page. */
    public record StatsResponse(long activeAuctions, long users, long bids) {
    }

    /** One row of the view v_auction_summary. */
    public record AuctionSummaryResponse(Integer auctionId, Integer productId, String productName, String sellerName,
                                         String status, LocalDateTime startDate, LocalDateTime endDate,
                                         BigDecimal currentPrice, long bidCount, BigDecimal highestBid,
                                         String winnerName, boolean productDeleted) {
    }

    public record ProductResponse(Integer productId, String name, String description, BigDecimal startingPrice,
                                  String imageUrl, String category, UserSummary seller, LocalDateTime publishedAt) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getStartingPrice(),
                    p.getImageUrl(), p.getCategory(), UserSummary.from(p.getSeller()), p.getPublishedAt());
        }
    }

    public record AuctionResponse(Integer auctionId, ProductResponse product, LocalDateTime startDate,
                                  LocalDateTime endDate, BigDecimal minIncrement, BigDecimal currentPrice,
                                  BigDecimal minimumBid, String status, boolean open, UserSummary winner) {
        public static AuctionResponse from(Auction a) {
            return new AuctionResponse(a.getId(), ProductResponse.from(a.getProduct()), a.getStartDate(),
                    a.getEndDate(), a.getMinIncrement(), a.getCurrentPrice(), a.getMinimumBid(), a.getStatus(),
                    a.isOpen(), UserSummary.from(a.getWinner()));
        }
    }

    public record BidResponse(Integer bidId, Integer auctionId, UserSummary user, BigDecimal amount,
                              LocalDateTime createdAt) {
        public static BidResponse from(Bid b) {
            return new BidResponse(b.getId(), b.getAuction().getId(), UserSummary.from(b.getUser()),
                    b.getAmount(), b.getCreatedAt());
        }
    }

    public record NotificationResponse(Integer notificationId, Integer userId, String type, String message,
                                       LocalDateTime createdAt, boolean read) {
        public static NotificationResponse from(Notification n) {
            return new NotificationResponse(n.getId(), n.getUser().getId(), n.getType(), n.getMessage(),
                    n.getCreatedAt(), n.isRead());
        }
    }

    public record SuggestionResponse(Integer suggestionId, Integer userId, Integer productId, String reason) {
        public static SuggestionResponse from(AiSuggestion s) {
            return new SuggestionResponse(s.getId(), s.getUser().getId(), s.getProduct().getId(), s.getReason());
        }
    }

    public record AuditLogResponse(Long auditId, String tableName, String operation, Integer recordId,
                                   Map<String, Object> oldData, Map<String, Object> newData, String dbUser,
                                   LocalDateTime changedAt, Integer appUserId, String source) {
        public static AuditLogResponse from(AuditLog a) {
            return new AuditLogResponse(a.getId(), a.getTableName(), a.getOperation(), a.getRecordId(),
                    a.getOldData(), a.getNewData(), a.getDbUser(), a.getChangedAt(), a.getAppUserId(),
                    a.getSource());
        }
    }

    /** Common format of every API error. */
    public record ErrorResponse(LocalDateTime timestamp, int status, String error, String message,
                                Map<String, String> fields) {
    }
}
