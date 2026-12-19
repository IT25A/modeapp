package com.example.backend.lending;

import com.example.backend.item.Item;
import com.example.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

public interface LoanRequestRepository
        extends JpaRepository<LoanRequest, Long> {

    List<LoanRequest> findByRequesterOrderByCreatedAtDesc(
        User requester
    );

    List<LoanRequest> findByOwnerOrderByCreatedAtDesc(
        User owner
    );

    List<LoanRequest> findByOwnerAndStatusOrderByCreatedAtDesc(
        User owner,
        LoanStatus status
    );

    List<LoanRequest> findByItemAndStatus(
        Item item,
        LoanStatus status
    );

    boolean existsByItemAndStatus(
        Item item,
        LoanStatus status
    );
    Optional<LoanRequest> findByIdAndOwner(
        Long id,
        User owner
    );

    Optional<LoanRequest> findByIdAndRequester(
        Long id,
        User requester
    );
}