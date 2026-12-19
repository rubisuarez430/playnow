package com.playnow.repository;

import com.playnow.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Data access for the bids table.
 */
public interface BidRepository extends JpaRepository<Bid, Integer> {

    List<Bid> findAllByOrderByCreatedAtDesc();

    /** Bid history of an auction, highest first. */
    List<Bid> findByAuctionIdOrderByAmountDesc(Integer auctionId);

    /** Highest bid of an auction (the winner when it closes). */
    Optional<Bid> findFirstByAuctionIdOrderByAmountDesc(Integer auctionId);
}
