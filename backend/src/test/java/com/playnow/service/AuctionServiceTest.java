package com.playnow.service;

import com.playnow.dto.AuctionRequest;
import com.playnow.dto.BidRequest;
import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ForbiddenException;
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
import org.junit.jupiter.api.BeforeEach;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the auctions and bids module.
 */
class AuctionServiceTest {

    private AuctionRepository auctionRepository;
    private BidRepository bidRepository;
    private NotificationService notificationService;
    private AuctionService service;
    private ApplicationEventPublisher events;

    private User seller;
    private User camila;
    private User diego;
    private Product product;

    @BeforeEach
    void setUp() {
        auctionRepository = mock(AuctionRepository.class);
        bidRepository = mock(BidRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        notificationService = mock(NotificationService.class);
        events = mock(ApplicationEventPublisher.class);
        service = new AuctionService(auctionRepository, bidRepository, productRepository, userRepository,
                notificationService, mock(AuditTrail.class), events);

        seller = TestData.user(2, Role.CLIENT);
        camila = TestData.user(3, Role.CLIENT);
        diego = TestData.user(4, Role.CLIENT);
        product = TestData.product(1, seller, "450000");
        when(userRepository.findById(2)).thenReturn(Optional.of(seller));
        when(userRepository.findById(3)).thenReturn(Optional.of(camila));
        when(userRepository.findById(4)).thenReturn(Optional.of(diego));
        when(productRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(product));
        when(auctionRepository.save(any(Auction.class))).thenAnswer(i -> i.getArgument(0));
        when(bidRepository.saveAndFlush(any(Bid.class))).thenAnswer(i -> i.getArgument(0));
    }

    private AuctionRequest auctionRequest(LocalDateTime start, LocalDateTime end) {
        return new AuctionRequest(1, start, end, new BigDecimal("20000"));
    }

    private BidRequest bidRequest(String amount) {
        return new BidRequest(new BigDecimal(amount));
    }

    @Test
    @DisplayName("A valid auction starts with the product's starting price")
    void createValidAuction() {
        LocalDateTime start = LocalDateTime.now().plusMinutes(1);
        Auction created = service.create(auctionRequest(start, start.plusDays(7)), 2);

        assertEquals(new BigDecimal("450000"), created.getCurrentPrice());
        assertEquals(AuctionStatus.ACTIVE, created.getStatus());
    }

    @Test
    @DisplayName("The end date must be after the start date")
    void createEndBeforeStart() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.create(auctionRequest(start, start.minusDays(1)), 2));
        assertEquals("endDate", e.getField());
    }

    @Test
    @DisplayName("An auction cannot last more than 30 days")
    void createTooLong() {
        LocalDateTime start = LocalDateTime.now().plusMinutes(1);

        assertThrows(BusinessRuleException.class, () -> service.create(auctionRequest(start, start.plusDays(40)), 2));
    }

    @Test
    @DisplayName("A product cannot have two active auctions")
    void createWithActiveAuction() {
        when(auctionRepository.existsByProductIdAndStatus(1, AuctionStatus.ACTIVE)).thenReturn(true);
        LocalDateTime start = LocalDateTime.now().plusMinutes(1);

        assertThrows(BusinessRuleException.class, () -> service.create(auctionRequest(start, start.plusDays(3)), 2));
    }

    @Test
    @DisplayName("A valid bid updates the price and notifies the outbid user and the seller")
    void placeValidBid() {
        Auction auction = TestData.openAuction(10, product, "450000", "20000");
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));
        when(bidRepository.findFirstByAuctionIdOrderByAmountDesc(10))
                .thenReturn(Optional.of(TestData.bid(1, auction, diego, "450000")));

        Bid bid = service.placeBid(10, 3, bidRequest("470000"));

        assertEquals(new BigDecimal("470000"), auction.getCurrentPrice());
        assertEquals(camila, bid.getUser());
        verify(notificationService).create(eq(diego), eq(NotificationType.OUTBID), anyString());
        verify(notificationService).create(eq(seller), eq(NotificationType.NEW_BID), anyString());
        verify(events).publishEvent(new AuctionChangedEvent(10, AuctionChangedEvent.BID));
    }

    @Test
    @DisplayName("A bid below the minimum bid is rejected")
    void placeBidBelowMinimum() {
        Auction auction = TestData.openAuction(10, product, "450000", "20000");
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));
        when(bidRepository.findFirstByAuctionIdOrderByAmountDesc(10)).thenReturn(Optional.empty());

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.placeBid(10, 3, bidRequest("460000")));
        assertEquals("amount", e.getField());
        verify(bidRepository, never()).saveAndFlush(any(Bid.class));
    }

    @Test
    @DisplayName("The seller cannot bid on their own product")
    void placeBidAsSeller() {
        Auction auction = TestData.openAuction(10, product, "450000", "20000");
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.placeBid(10, 2, bidRequest("500000")));
        assertTrue(e.getMessage().contains("vendedor"));
    }

    @Test
    @DisplayName("A user cannot outbid themselves")
    void placeBidWhenAlreadyHighest() {
        Auction auction = TestData.openAuction(10, product, "470000", "20000");
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));
        when(bidRepository.findFirstByAuctionIdOrderByAmountDesc(10))
                .thenReturn(Optional.of(TestData.bid(1, auction, camila, "470000")));

        assertThrows(BusinessRuleException.class, () -> service.placeBid(10, 3, bidRequest("600000")));
    }

    @Test
    @DisplayName("Bids are not accepted after the auction closes")
    void placeBidOnClosedAuction() {
        Auction auction = TestData.openAuction(10, product, "450000", "20000");
        auction.setEndDate(LocalDateTime.now().minusMinutes(1));
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));

        assertThrows(BusinessRuleException.class, () -> service.placeBid(10, 3, bidRequest("500000")));
    }

    @Test
    @DisplayName("Closing an auction declares the highest bidder as winner")
    void closeNowDeclaresWinner() {
        Auction auction = TestData.openAuction(10, product, "470000", "20000");
        when(auctionRepository.findById(10)).thenReturn(Optional.of(auction));
        when(bidRepository.findFirstByAuctionIdOrderByAmountDesc(10))
                .thenReturn(Optional.of(TestData.bid(2, auction, camila, "470000")));

        Auction closed = service.closeNow(10, 1);

        assertEquals(AuctionStatus.FINISHED, closed.getStatus());
        assertEquals(camila, closed.getWinner());
        verify(notificationService).create(eq(camila), eq(NotificationType.AUCTION_WON), anyString());
        verify(notificationService).create(eq(seller), eq(NotificationType.AUCTION_FINISHED), anyString());
    }

    @Test
    @DisplayName("Only the seller of the product can create its auction (403)")
    void createForAnotherSellersProduct() {
        LocalDateTime start = LocalDateTime.now().plusMinutes(1);

        assertThrows(ForbiddenException.class, () -> service.create(auctionRequest(start, start.plusDays(3)), 3));
    }

    @Test
    @DisplayName("Auctions of deleted products are not listed")
    void listHidesDeletedProducts() {
        Auction a = TestData.openAuction(1, product, "450000", "20000");
        Auction b = TestData.openAuction(2, TestData.product(2, seller, "300000"), "300000", "10000");
        b.getProduct().markDeleted();
        when(auctionRepository.findByStatusOrderByEndDateAsc(AuctionStatus.ACTIVE)).thenReturn(List.of(a, b));

        assertEquals(List.of(a), service.list("active", null));
    }

    @Test
    @DisplayName("Searching auctions filters by product name")
    void listFiltersByName() {
        Auction a = TestData.openAuction(1, product, "450000", "20000");
        Auction b = TestData.openAuction(2, TestData.product(2, seller, "300000"), "300000", "10000");
        b.getProduct().setName("Reloj antiguo");
        when(auctionRepository.findByStatusOrderByEndDateAsc(AuctionStatus.ACTIVE)).thenReturn(List.of(a, b));

        assertEquals(List.of(b), service.list("active", "reloj"));
    }

    @Test
    @DisplayName("Amounts are formatted as Colombian pesos")
    void formatPesos() {
        assertEquals("$910.000", AuctionService.formatPesos(new BigDecimal("910000")));
        assertEquals("$1.250.000", AuctionService.formatPesos(new BigDecimal("1250000.00")));
    }
}
