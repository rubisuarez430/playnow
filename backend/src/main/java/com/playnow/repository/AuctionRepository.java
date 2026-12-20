package com.playnow.repository;

import com.playnow.model.Auction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access for the auctions table.
 */
public interface AuctionRepository extends JpaRepository<Auction, Integer> {

    List<Auction> findAllByOrderByIdAsc();

    List<Auction> findByStatusOrderByEndDateAsc(String status);

    /** Active auctions whose end date has passed (they must be finished). */
    List<Auction> findByStatusAndEndDateBefore(String status, LocalDateTime date);

    boolean existsByProductIdAndStatus(Integer productId, String status);

    long countByStatus(String status);
}
