package com.example.backend.lendingTest;

import com.example.backend.friend.FriendshipService;
import com.example.backend.item.Item;
import com.example.backend.item.ItemRepository;
import com.example.backend.lending.*;
import com.example.backend.lending.dto.LoanRequestResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the loan request service, including creation, processing and cancellation of requests.
 */
@ExtendWith(MockitoExtension.class)
class LoanRequestServiceTest {

    @Mock private LoanRequestRepository loanRequestRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private UserRepository userRepository;
    @Mock private FriendshipService friendshipService;
    @InjectMocks private LoanRequestService loanRequestService;

    private static final String REQUESTER_EMAIL = "anna@test.de";

    // Creates a user with an assigned ID for test data.
    private User user(Long id, String username, String email) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUsername(username);
        user.setEmail(email);
        return user;
    }

    // Creates an item with the specified owner and borrowing status.
    private Item item(Long id, User owner, boolean borrowed) {
        Item item = new Item();
        ReflectionTestUtils.setField(item, "id", id);
        item.setName("Sommerkleid");
        item.setOwner(owner);
        item.setBorrowed(borrowed);
        return item;
    }

    // Creates a loan request with the specified status and end date.
    private LoanRequest request(Long id, Item item, User requester, User owner,
                                LoanStatus status, LocalDate until) {
        LoanRequest request = new LoanRequest();
        ReflectionTestUtils.setField(request, "id", id);
        request.setItem(item);
        request.setRequester(requester);
        request.setOwner(owner);
        request.setStatus(status);
        request.setRequestedUntil(until);
        return request;
    }

    // Stubs the lookup of the requesting user.
    private void requesterAndOwnerStubs(User requester, User owner) {
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(requester));
    }

    // CREATE REQUESTS

    @Test
    void shouldCreateLoanRequest() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, false);
        LocalDate until = LocalDate.now().plusDays(5);
        requesterAndOwnerStubs(anna, ben);
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(true);
        when(loanRequestRepository.existsByItemAndStatus(item, LoanStatus.PENDING)).thenReturn(false);
        when(loanRequestRepository.save(any())).thenAnswer(inv -> {
            LoanRequest saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 20L);
            return saved;
        });

        LoanRequestResponse response = loanRequestService.createRequest(REQUESTER_EMAIL, 10L, until);

        assertEquals(20L, response.id());
        assertEquals(10L, response.itemId());
        assertEquals("Sommerkleid", response.itemName());
        assertEquals(LoanStatus.PENDING, response.status());
        assertEquals(1L, response.requesterId());
        assertEquals(2L, response.ownerId());
        verify(loanRequestRepository).save(any(LoanRequest.class));
    }

    @Test
    void shouldRejectCreateWhenRequesterMissing() {
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verifyNoInteractions(itemRepository, friendshipService, loanRequestRepository);
    }

    @Test
    void shouldRejectCreateWhenItemMissing() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verifyNoInteractions(friendshipService, loanRequestRepository);
    }

    @Test
    void shouldRejectBorrowingOwnItem() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        Item item = item(10L, anna, false);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verifyNoInteractions(friendshipService);
        verify(loanRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectBorrowingFromNonFriend() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, false);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(false);
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verify(loanRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectNullRequestedUntil() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, false);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(true);
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, null));
    }

    @Test
    void shouldRejectPastRequestedUntil() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, false);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(true);
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().minusDays(1)));
    }

    @Test
    void shouldRejectAlreadyBorrowedItem() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, true);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(true);
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verify(loanRequestRepository, never()).existsByItemAndStatus(any(), any());
    }

    @Test
    void shouldRejectWhenPendingRequestAlreadyExists() {
        User anna = user(1L, "anna", REQUESTER_EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Item item = item(10L, ben, false);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(anna));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(friendshipService.areFriends(anna, ben)).thenReturn(true);
        when(loanRequestRepository.existsByItemAndStatus(item, LoanStatus.PENDING)).thenReturn(true);
        assertThrows(RuntimeException.class,
                () -> loanRequestService.createRequest(REQUESTER_EMAIL, 10L, LocalDate.now().plusDays(1)));
        verify(loanRequestRepository, never()).save(any());
    }

    // RETRIEVE REQUESTS

    @Test
    void shouldReturnReceivedRequests() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(3L, item(10L, owner, false), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByOwnerOrderByCreatedAtDesc(owner)).thenReturn(List.of(loan));
        List<LoanRequestResponse> result = loanRequestService.getReceivedRequests("ben@test.de");
        assertEquals(1, result.size());
        assertEquals("anna", result.get(0).requesterUsername());
    }

    @Test
    void shouldReturnSentRequests() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(3L, item(10L, owner, false), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(requester));
        when(loanRequestRepository.findByRequesterOrderByCreatedAtDesc(requester)).thenReturn(List.of(loan));
        List<LoanRequestResponse> result = loanRequestService.getSentRequests(REQUESTER_EMAIL);
        assertEquals(1, result.size());
        assertEquals("ben", result.get(0).ownerUsername());
    }

    // ACCEPT AND REJECT REQUESTS

    @Test
    void shouldAcceptLoanRequestAndMarkItemBorrowed() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        Item item = item(10L, owner, false);
        LocalDate until = LocalDate.now().plusDays(3);
        LoanRequest loan = request(4L, item, requester, owner, LoanStatus.PENDING, until);
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));

        LoanRequestResponse response = loanRequestService.acceptRequest("ben@test.de", 4L);

        assertEquals(LoanStatus.ACTIVE, response.status());
        assertTrue(item.isBorrowed());
        assertEquals(until, item.getBorrowedUntil());
        assertNotNull(loan.getAcceptedAt());
    }

    @Test
    void shouldRejectAcceptWhenRequestNotFound() {
        User owner = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> loanRequestService.acceptRequest("ben@test.de", 4L));
    }

    @Test
    void shouldRejectAcceptWhenNotPending() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.REJECTED, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));
        assertThrows(RuntimeException.class, () -> loanRequestService.acceptRequest("ben@test.de", 4L));
    }

    @Test
    void shouldRejectAcceptWhenItemAlreadyBorrowed() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(4L, item(10L, owner, true), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));
        assertThrows(RuntimeException.class, () -> loanRequestService.acceptRequest("ben@test.de", 4L));
    }

    @Test
    void shouldRejectLoanRequest() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));
        assertEquals(LoanStatus.REJECTED, loanRequestService.rejectRequest("ben@test.de", 4L).status());
    }

    @Test
    void shouldRejectRejectWhenNotPending() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.ACTIVE, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));
        assertThrows(RuntimeException.class, () -> loanRequestService.rejectRequest("ben@test.de", 4L));
    }

    // RETURN ITEMS

    @Test
    void shouldConfirmReturnAndMakeItemAvailable() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        Item item = item(10L, owner, true);
        item.setBorrowedUntil(LocalDate.now().plusDays(1));
        LoanRequest loan = request(4L, item, requester, owner, LoanStatus.ACTIVE, LocalDate.now().plusDays(1));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));

        LoanRequestResponse response = loanRequestService.confirmReturn("ben@test.de", 4L);

        assertEquals(LoanStatus.RETURNED, response.status());
        assertFalse(item.isBorrowed());
        assertNull(item.getBorrowedUntil());
        assertNotNull(loan.getReturnedAt());
    }

    @Test
    void shouldRejectReturnWhenLoanNotActive() {
        User owner = user(2L, "ben", "ben@test.de");
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("ben@test.de")).thenReturn(Optional.of(owner));
        when(loanRequestRepository.findByIdAndOwner(4L, owner)).thenReturn(Optional.of(loan));
        assertThrows(RuntimeException.class, () -> loanRequestService.confirmReturn("ben@test.de", 4L));
    }

    // CANCEL REQUESTS

    @Test
    void shouldCancelPendingRequest() {
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        User owner = user(2L, "ben", "ben@test.de");
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.PENDING, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(requester));
        when(loanRequestRepository.findByIdAndRequester(4L, requester)).thenReturn(Optional.of(loan));
        assertEquals(LoanStatus.CANCELLED, loanRequestService.cancelRequest(REQUESTER_EMAIL, 4L).status());
    }

    @Test
    void shouldRejectCancelWhenRequestNotPending() {
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        User owner = user(2L, "ben", "ben@test.de");
        LoanRequest loan = request(4L, item(10L, owner, false), requester, owner,
                LoanStatus.ACTIVE, LocalDate.now().plusDays(3));
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(requester));
        when(loanRequestRepository.findByIdAndRequester(4L, requester)).thenReturn(Optional.of(loan));
        assertThrows(RuntimeException.class, () -> loanRequestService.cancelRequest(REQUESTER_EMAIL, 4L));
    }

    @Test
    void shouldRejectCancelWhenRequestDoesNotBelongToRequester() {
        User requester = user(1L, "anna", REQUESTER_EMAIL);
        when(userRepository.findByEmail(REQUESTER_EMAIL)).thenReturn(Optional.of(requester));
        when(loanRequestRepository.findByIdAndRequester(4L, requester)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> loanRequestService.cancelRequest(REQUESTER_EMAIL, 4L));
    }
}