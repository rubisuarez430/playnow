package com.playnow.controller;

import com.playnow.dto.ApiResponses.AuctionResponse;
import com.playnow.dto.ApiResponses.BidResponse;
import com.playnow.dto.AuctionRequest;
import com.playnow.dto.BidRequest;
import com.playnow.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Auction and bid endpoints.
 */
@RestController
@RequestMapping("/api")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    /** GET /api/auctions?status=active|finished|all&search= - lists auctions. */
    @GetMapping("/auctions")
    public List<AuctionResponse> list(@RequestParam(required = false) String status,
                                      @RequestParam(required = false) String search) {
        return auctionService.list(status, search).stream().map(AuctionResponse::from).toList();
    }

    /** GET /api/auctions/{id} - returns one auction. */
    @GetMapping("/auctions/{id}")
    public AuctionResponse get(@PathVariable Integer id) {
        return AuctionResponse.from(auctionService.findById(id));
    }

    /** POST /api/auctions - creates an auction for a product. */
    @PostMapping("/auctions")
    @ResponseStatus(HttpStatus.CREATED)
    public AuctionResponse create(@Valid @RequestBody AuctionRequest request) {
        return AuctionResponse.from(auctionService.create(request));
    }

    /** POST /api/auctions/{id}/close - closes the auction now and declares the winner (administrator). */
    @PostMapping("/auctions/{id}/close")
    public AuctionResponse close(@PathVariable Integer id) {
        return AuctionResponse.from(auctionService.closeNow(id));
    }

    /** GET /api/auctions/{id}/bids - bid history, highest first. */
    @GetMapping("/auctions/{id}/bids")
    public List<BidResponse> bids(@PathVariable Integer id) {
        return auctionService.listBids(id).stream().map(BidResponse::from).toList();
    }

    /** POST /api/auctions/{id}/bids - places a bid. */
    @PostMapping("/auctions/{id}/bids")
    @ResponseStatus(HttpStatus.CREATED)
    public BidResponse placeBid(@PathVariable Integer id, @Valid @RequestBody BidRequest request) {
        return BidResponse.from(auctionService.placeBid(id, request));
    }

    /** GET /api/bids - every bid, newest first. */
    @GetMapping("/bids")
    public List<BidResponse> allBids() {
        return auctionService.listAllBids().stream().map(BidResponse::from).toList();
    }
}
