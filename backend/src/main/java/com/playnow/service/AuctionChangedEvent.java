package com.playnow.service;

/**
 * Published when an auction changes (new auction, new bid or closed).
 * It is delivered to the browsers after the transaction commits.
 */
public record AuctionChangedEvent(Integer auctionId, String type) {

    public static final String CREATED = "created";
    public static final String BID = "bid";
    public static final String FINISHED = "finished";
}
