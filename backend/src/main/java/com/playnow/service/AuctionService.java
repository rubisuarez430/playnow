package com.playnow.service;

import com.playnow.dto.AuctionRequest;
import com.playnow.dto.BidRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ForbiddenException;
import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.Auction;
import com.playnow.model.AuctionStatus;
import com.playnow.model.Bid;
import com.playnow.model.NotificationType;
import com.playnow.model.Product;
import com.playnow.model.Role;
import com.playnow.model.User;
import com.playnow.repository.AuctionRepository;
import com.playnow.repository.BidRepository;
import com.playnow.repository.ProductRepository;
import com.playnow.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Auction and bid business logic.
 */
@Service
public class AuctionService {

    /** Margin to accept a start date equal to the current time. */
    private static final Duration START_MARGIN = Duration.ofMinutes(5);
    private static final Duration MIN_DURATION = Duration.ofHours(1);
    private static final Duration MAX_DURATION = Duration.ofDays(30);
    private static final int MAX_DAYS_TO_START = 60;
    private static final String STATUS_ALL = "all";

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditTrail auditTrail;
    private final ApplicationEventPublisher events;

    public AuctionService(AuctionRepository auctionRepository, BidRepository bidRepository,
                          ProductRepository productRepository, UserRepository userRepository,
                          NotificationService notificationService, AuditTrail auditTrail,
                          ApplicationEventPublisher events) {
        this.auctionRepository = auctionRepository;
        this.bidRepository = bidRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.auditTrail = auditTrail;
        this.events = events;
    }

    /** Lists auctions by status (active, finished or all) and product name. */
    @Transactional(readOnly = true)
    public List<Auction> list(String status, String search) {
        String text = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<Auction> auctions;
        if (status == null || status.isBlank() || AuctionStatus.ACTIVE.equalsIgnoreCase(status)) {
            auctions = auctionRepository.findByStatusOrderByEndDateAsc(AuctionStatus.ACTIVE);
        } else if (AuctionStatus.FINISHED.equalsIgnoreCase(status)) {
            auctions = auctionRepository.findByStatusOrderByEndDateAsc(AuctionStatus.FINISHED);
        } else if (STATUS_ALL.equalsIgnoreCase(status)) {
            auctions = auctionRepository.findAllByOrderByIdAsc();
        } else {
            throw new BusinessRuleException("status", "El estado debe ser 'active', 'finished' o 'all'.");
        }
        // Auctions of deleted products are no longer shown
        return auctions.stream()
                .filter(a -> !a.getProduct().isDeleted())
                .filter(a -> text.isEmpty() || a.getProduct().getName().toLowerCase(Locale.ROOT).contains(text))
                .toList();
    }

    @Transactional(readOnly = true)
    public Auction findById(Integer auctionId) {
        return auctionRepository.findById(auctionId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la subasta con id " + auctionId + "."));
    }

    /** Bid history of an auction, highest first. */
    @Transactional(readOnly = true)
    public List<Bid> listBids(Integer auctionId) {
        findById(auctionId);
        return bidRepository.findByAuctionIdOrderByAmountDesc(auctionId);
    }

    /** Every bid, newest first. */
    @Transactional(readOnly = true)
    public List<Bid> listAllBids() {
        return bidRepository.findAllByOrderByCreatedAtDesc();
    }

    /** Number of auctions that accept bids or will start soon. */
    @Transactional(readOnly = true)
    public long countActive() {
        return auctionRepository.countByStatus(AuctionStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public long countBids() {
        return bidRepository.count();
    }

    /** Creates an auction for a product of the authenticated client, checking the dates. */
    @Transactional
    public Auction create(AuctionRequest request, Integer sellerId) {
        auditTrail.tag(sellerId, AuditTrail.SOURCE_API);
        Product product = productRepository.findByIdAndDeletedAtIsNull(request.productId())
                .orElseThrow(() -> new BusinessRuleException("productId", "El producto seleccionado no existe."));
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new ForbiddenException("Solo el vendedor del producto puede crear su subasta.");
        }
        if (auctionRepository.existsByProductIdAndStatus(product.getId(), AuctionStatus.ACTIVE)) {
            throw new BusinessRuleException("productId", "Este producto ya tiene una subasta activa.");
        }
        validateDates(request.startDate(), request.endDate());

        Auction auction = new Auction();
        auction.setProduct(product);
        auction.setStartDate(request.startDate());
        auction.setEndDate(request.endDate());
        auction.setMinIncrement(request.minIncrement());
        auction.setCurrentPrice(product.getStartingPrice());
        auction.setStatus(AuctionStatus.ACTIVE);
        Auction saved = auctionRepository.save(auction);
        events.publishEvent(new AuctionChangedEvent(saved.getId(), AuctionChangedEvent.CREATED));
        return saved;
    }

    /** Places a bid when the auction is open and the amount reaches the minimum bid. */
    @Transactional
    public Bid placeBid(Integer auctionId, Integer bidderId, BidRequest request) {
        auditTrail.tag(bidderId, AuditTrail.SOURCE_API);
        Auction auction = findById(auctionId);
        if (!auction.isOpen()) {
            throw new BusinessRuleException(null, auction.isScheduled()
                    ? "La subasta todavía no ha comenzado."
                    : "La subasta ya cerró y no recibe más pujas.");
        }
        User bidder = userRepository.findById(bidderId)
                .orElseThrow(() -> new BusinessRuleException(null, "El usuario no existe."));
        if (bidder.isBlocked() || !Role.CLIENT.equals(bidder.getRole())) {
            throw new BusinessRuleException(null, "Solo los clientes activos pueden pujar.");
        }
        User seller = auction.getProduct().getSeller();
        if (bidder.getId().equals(seller.getId())) {
            throw new BusinessRuleException(null, "El vendedor no puede pujar por su propio producto.");
        }
        Optional<Bid> highest = bidRepository.findFirstByAuctionIdOrderByAmountDesc(auctionId);
        if (highest.isPresent() && highest.get().getUser().getId().equals(bidder.getId())) {
            throw new BusinessRuleException(null, "Ya tienes la puja más alta en esta subasta.");
        }
        if (request.amount().compareTo(auction.getMinimumBid()) < 0) {
            throw new BusinessRuleException("amount",
                    "La puja debe ser igual o mayor a " + formatPesos(auction.getMinimumBid()) + ".");
        }

        // Notify the previous highest bidder and the seller
        String productName = auction.getProduct().getName();
        highest.ifPresent(previous -> notificationService.create(previous.getUser(), NotificationType.OUTBID,
                "Tu puja en \"" + productName + "\" fue superada."));
        notificationService.create(seller, NotificationType.NEW_BID,
                "Recibiste una puja de " + formatPesos(request.amount()) + " en \"" + productName + "\".");

        Bid bid = new Bid();
        bid.setAuction(auction);
        bid.setUser(bidder);
        bid.setAmount(request.amount());
        auction.setCurrentPrice(request.amount());
        auctionRepository.save(auction);
        // Flush now so a database rule or a concurrent change is reported inside this call
        Bid saved = bidRepository.saveAndFlush(bid);
        events.publishEvent(new AuctionChangedEvent(auctionId, AuctionChangedEvent.BID));
        return saved;
    }

    /** An administrator closes an active auction early and the winner is declared. */
    @Transactional
    public Auction closeNow(Integer auctionId, Integer adminId) {
        auditTrail.tag(adminId, AuditTrail.SOURCE_API);
        Auction auction = findById(auctionId);
        if (!AuctionStatus.ACTIVE.equals(auction.getStatus())) {
            throw new BusinessRuleException(null, "La subasta ya está finalizada.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (auction.getStartDate().isAfter(now)) {
            auction.setStartDate(now.minusSeconds(1));
        }
        auction.setEndDate(now);
        finish(auction);
        Auction saved = auctionRepository.save(auction);
        events.publishEvent(new AuctionChangedEvent(auctionId, AuctionChangedEvent.FINISHED));
        return saved;
    }

    /** Every minute, finishes the auctions whose end date has passed. */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void finishExpiredAuctions() {
        List<Auction> expired = auctionRepository.findByStatusAndEndDateBefore(AuctionStatus.ACTIVE, LocalDateTime.now());
        if (expired.isEmpty()) {
            return;
        }
        auditTrail.tag(null, AuditTrail.SOURCE_SCHEDULER);
        expired.forEach(this::finish);
        auctionRepository.saveAll(expired);
        expired.forEach(a -> events.publishEvent(new AuctionChangedEvent(a.getId(), AuctionChangedEvent.FINISHED)));
    }

    /** Marks the auction as finished, assigns the winner and sends the notifications. */
    private void finish(Auction auction) {
        String productName = auction.getProduct().getName();
        Optional<Bid> best = bidRepository.findFirstByAuctionIdOrderByAmountDesc(auction.getId());
        best.ifPresent(bid -> {
            auction.setWinner(bid.getUser());
            notificationService.create(bid.getUser(), NotificationType.AUCTION_WON,
                    "¡Ganaste la subasta de \"" + productName + "\"!");
        });
        notificationService.create(auction.getProduct().getSeller(), NotificationType.AUCTION_FINISHED,
                "Tu subasta de \"" + productName + "\" finalizó"
                        + best.map(b -> " con un precio de " + formatPesos(b.getAmount()) + ".").orElse(" sin pujas."));
        auction.setStatus(AuctionStatus.FINISHED);
    }

    private void validateDates(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now();
        if (start.isBefore(now.minus(START_MARGIN))) {
            throw new BusinessRuleException("startDate", "La fecha de inicio no puede estar en el pasado.");
        }
        if (start.isAfter(now.plusDays(MAX_DAYS_TO_START))) {
            throw new BusinessRuleException("startDate", "La subasta debe empezar dentro de los próximos 60 días.");
        }
        if (!end.isAfter(start)) {
            throw new BusinessRuleException("endDate", "La fecha de cierre debe ser posterior a la fecha de inicio.");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0) {
            throw new BusinessRuleException("endDate", "La subasta debe durar al menos 1 hora.");
        }
        if (duration.compareTo(MAX_DURATION) > 0) {
            throw new BusinessRuleException("endDate", "La subasta no puede durar más de 30 días.");
        }
    }

    /** Formats a value as Colombian pesos, e.g. $910.000. */
    static String formatPesos(BigDecimal value) {
        return "$" + String.format(Locale.US, "%,.0f", value).replace(',', '.');
    }
}
