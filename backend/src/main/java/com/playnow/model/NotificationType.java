package com.playnow.model;

/**
 * Allowed values of notifications.type.
 */
public final class NotificationType {

    /** The user's bid was outbid by another user. */
    public static final String OUTBID = "outbid";
    /** The seller received a new bid. */
    public static final String NEW_BID = "new_bid";
    /** The user won an auction. */
    public static final String AUCTION_WON = "auction_won";
    /** The seller's auction finished. */
    public static final String AUCTION_FINISHED = "auction_finished";

    private NotificationType() {
    }
}
