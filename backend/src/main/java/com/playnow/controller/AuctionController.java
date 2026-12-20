package com.playnow.controller;

import com.playnow.dto.ApiResponses.AuctionResponse;
import com.playnow.dto.ApiResponses.BidResponse;
import com.playnow.dto.AuctionRequest;
import com.playnow.dto.BidRequest;
import com.playnow.security.CurrentUser;
import com.playnow.service.AuctionService;
import com.playnow.service.LiveUpdateService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * Auction and bid endpoints, including the real-time stream.
 */
@RestController
@RequestMapping("/api")
public class AuctionController {

    private final AuctionService auctionService;
    private final LiveUpdateService liveUpdates;
    private final CurrentUser currentUser;

    public AuctionController(AuctionService auctionService, LiveUpdateService liveUpdates, CurrentUser currentUser) {
        this.auctionService = auctionService;
        this.liveUpdates = liveUpdates;
        this.currentUser = currentUser;
    }

    /** GET /api/auctions?status=active|finished|all&search=&page=&size= - lists auctions. */
    @GetMapping("/auctions")
    public List<AuctionResponse> list(@RequestParam(required = false) String status,
                                      @RequestParam(required = false) String search,
                                      @RequestParam(required = false) Integer page,
                                      @RequestParam(required = false) Integer size,
                                      HttpServletResponse response) {
        List<AuctionResponse> all = auctionService.list(status, search).stream().map(AuctionResponse::from).toList();
        return Pagination.apply(all, page, size, response);
    }

    /** GET /api/auctions/stream - Server-Sent Events: a message every time an auction changes. */
    @GetMapping(value = "/auctions/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return liveUpdates.subscribe();
    }

    /** GET /api/auctions/{id} - returns one auction. */
    @GetMapping("/auctions/{id}")
    public AuctionResponse get(@PathVariable Integer id) {
        return AuctionResponse.from(auctionService.findById(id));
    }

    /** POST /api/auctions - creates an auction for a product of the authenticated client. */
    @PostMapping("/auctions")
    @ResponseStatus(HttpStatus.CREATED)
    public AuctionResponse create(@Valid @RequestBody AuctionRequest request) {
        return AuctionResponse.from(auctionService.create(request, currentUser.require().id()));
    }

    /** POST /api/auctions/{id}/close - closes the auction now and declares the winner (administrator). */
    @PostMapping("/auctions/{id}/close")
    public AuctionResponse close(@PathVariable Integer id) {
        return AuctionResponse.from(auctionService.closeNow(id, currentUser.require().id()));
    }

    /** GET /api/auctions/{id}/bids - bid history, highest first. */
    @GetMapping("/auctions/{id}/bids")
    public List<BidResponse> bids(@PathVariable Integer id) {
        return auctionService.listBids(id).stream().map(BidResponse::from).toList();
    }

    /** POST /api/auctions/{id}/bids - the authenticated client places a bid. */
    @PostMapping("/auctions/{id}/bids")
    @ResponseStatus(HttpStatus.CREATED)
    public BidResponse placeBid(@PathVariable Integer id, @Valid @RequestBody BidRequest request) {
        return BidResponse.from(auctionService.placeBid(id, currentUser.require().id(), request));
    }

    /** GET /api/bids - every bid, newest first. */
    @GetMapping("/bids")
    public List<BidResponse> allBids() {
        return auctionService.listAllBids().stream().map(BidResponse::from).toList();
    }
}
