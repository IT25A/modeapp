package com.example.backend.lending;

import com.example.backend.lending.dto.CreateLoanRequest;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.example.backend.lending.dto.LoanRequestResponse;

@RestController
@RequestMapping("/api/loans")
public class LoanRequestController {

    private final LoanRequestService loanRequestService;

    public LoanRequestController(
            LoanRequestService loanRequestService) {
        this.loanRequestService = loanRequestService;
    }

    @PostMapping
    public LoanRequestResponse createRequest(
            @Valid @RequestBody CreateLoanRequest request,
            Authentication authentication) {

        return loanRequestService.createRequest(
            authentication.getName(),
            request.itemId(),
            request.requestedUntil()
        );
    }

    @GetMapping("/received")
    public List<LoanRequestResponse> getReceivedRequests(
            Authentication authentication) {

        return loanRequestService.getReceivedRequests(
            authentication.getName()
        );
    }

    @GetMapping("/sent")
    public List<LoanRequestResponse> getSentRequests(
            Authentication authentication) {

        return loanRequestService.getSentRequests(
            authentication.getName()
        );
    }

    @PatchMapping("/{id}/accept")
    public LoanRequestResponse acceptRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.acceptRequest(
            authentication.getName(),
            id
        );
    }

    @PatchMapping("/{id}/reject")
    public LoanRequestResponse   rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.rejectRequest(
            authentication.getName(),
            id
        );
    }

    @PatchMapping("/{id}/return")
    public LoanRequestResponse  confirmReturn(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.confirmReturn(
            authentication.getName(),
            id
        );
    }

    @PatchMapping("/{id}/cancel")
    public LoanRequestResponse cancelRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.cancelRequest(
            authentication.getName(),
            id
        );
    }
}