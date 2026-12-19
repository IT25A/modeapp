package com.example.backend.lending;

import com.example.backend.friend.FriendshipService;
import com.example.backend.item.Item;
import com.example.backend.item.ItemRepository;
import com.example.backend.lending.dto.LoanRequestResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanRequestService {

    private final LoanRequestRepository loanRequestRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final FriendshipService friendshipService;

    public LoanRequestService(
            LoanRequestRepository loanRequestRepository,
            ItemRepository itemRepository,
            UserRepository userRepository,
            FriendshipService friendshipService) {

        this.loanRequestRepository = loanRequestRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("User not found")
            );
    }
    @Transactional
    public LoanRequestResponse createRequest(
            String currentEmail,
            Long itemId,
            LocalDate requestedUntil) {

        User requester = getUserByEmail(currentEmail);

        Item item = itemRepository.findById(itemId)
            .orElseThrow(() ->
                new RuntimeException("Item not found")
            );

        User owner = item.getOwner();

        if (requester.getId().equals(owner.getId())) {
            throw new RuntimeException(
                "You cannot borrow your own item"
            );
        }

        if (!friendshipService.areFriends(requester, owner)) {
            throw new RuntimeException(
                "You must be friends to borrow this item"
            );
        }

        if (requestedUntil == null ||
                requestedUntil.isBefore(LocalDate.now())) {
            throw new RuntimeException(
                "Invalid return date"
            );
        }

        if (item.isBorrowed()) {
            throw new RuntimeException(
                "Item is already borrowed"
            );
        }

        if (loanRequestRepository.existsByItemAndStatus(
                item, LoanStatus.PENDING)) {
            throw new RuntimeException(
                "There is already a pending request for this item"
            );
        }

        LoanRequest request = new LoanRequest();
        request.setItem(item);
        request.setRequester(requester);
        request.setOwner(owner);
        request.setRequestedUntil(requestedUntil);
        request.setStatus(LoanStatus.PENDING);

        return toResponse(loanRequestRepository.save(request));
    }
    @Transactional(readOnly = true)
    public List<LoanRequestResponse> getReceivedRequests(String currentEmail) {

        User owner = getUserByEmail(currentEmail);

        return loanRequestRepository
        .findByOwnerOrderByCreatedAtDesc(owner)
        .stream()
        .map(this::toResponse)
        .toList();
        }
    @Transactional(readOnly = true)
    public List<LoanRequestResponse> getSentRequests(String currentEmail) {

        User requester = getUserByEmail(currentEmail);

        return loanRequestRepository
            .findByRequesterOrderByCreatedAtDesc(requester)
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }
    @Transactional
    public LoanRequestResponse acceptRequest(
            String currentEmail,
            Long requestId) {

        User owner = getUserByEmail(currentEmail);

        LoanRequest request = loanRequestRepository
            .findByIdAndOwner(requestId, owner)
            .orElseThrow(() ->
                new RuntimeException("Loan request not found")
            );

        if (request.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException(
                "Request is not pending"
            );
        }

        Item item = request.getItem();

        if (item.isBorrowed()) {
            throw new RuntimeException(
                "Item is already borrowed"
            );
        }

        item.setBorrowed(true);

        // Nur verwenden, wenn borrowedUntil in Item vom Typ LocalDate ist.
        item.setBorrowedUntil(request.getRequestedUntil());

        request.setStatus(LoanStatus.ACTIVE);
        request.setAcceptedAt(LocalDateTime.now());

        return toResponse(request);
    }
    @Transactional
    public LoanRequestResponse rejectRequest(
            String currentEmail,
            Long requestId) {

        User owner = getUserByEmail(currentEmail);

        LoanRequest request = loanRequestRepository
            .findByIdAndOwner(requestId, owner)
            .orElseThrow(() ->
                new RuntimeException("Loan request not found")
            );

        if (request.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException(
                "Request is not pending"
            );
        }

        request.setStatus(LoanStatus.REJECTED);

        return toResponse(request);
    }
    @Transactional
    public LoanRequestResponse confirmReturn(
            String currentEmail,
            Long requestId) {

        User owner = getUserByEmail(currentEmail);

        LoanRequest request = loanRequestRepository
            .findByIdAndOwner(requestId, owner)
            .orElseThrow(() ->
                new RuntimeException("Loan request not found")
            );

        if (request.getStatus() != LoanStatus.ACTIVE) {
            throw new RuntimeException(
                "Loan is not active"
            );
        }

        Item item = request.getItem();

        item.setBorrowed(false);
        item.setBorrowedUntil(null);

        request.setStatus(LoanStatus.RETURNED);
        request.setReturnedAt(LocalDateTime.now());

        return toResponse(request);
    }
    @Transactional
    public LoanRequestResponse cancelRequest(
            String currentEmail,
            Long requestId) {

        User requester = getUserByEmail(currentEmail);

        LoanRequest request = loanRequestRepository
            .findByIdAndRequester(requestId, requester)
            .orElseThrow(() ->
                new RuntimeException("Loan request not found")
            );

        if (request.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException(
                "Only pending requests can be cancelled"
            );
        }

        request.setStatus(LoanStatus.CANCELLED);

        return toResponse(request);
    }
    private LoanRequestResponse toResponse(LoanRequest request) {

        return new LoanRequestResponse(
            request.getId(),
            request.getItem().getId(),
            request.getItem().getName(),
            request.getRequester().getId(),
            request.getRequester().getUsername(),
            request.getOwner().getId(),
            request.getOwner().getUsername(),
            request.getStatus(),
            request.getRequestedUntil(),
            request.getCreatedAt(),
            request.getAcceptedAt(),
            request.getReturnedAt()
        );
    }
}