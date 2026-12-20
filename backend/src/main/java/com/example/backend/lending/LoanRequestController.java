package com.example.backend.lending;

import com.example.backend.lending.dto.CreateLoanRequest;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.example.backend.lending.dto.LoanRequestResponse;

/**
 * Controller für die Verwaltung von Ausleihanfragen.
 * Stellt Endpunkte zum Erstellen und Verwalten von Anfragen bereit.
 */
@RestController
@RequestMapping("/api/loans")
public class LoanRequestController {

    private final LoanRequestService loanRequestService;

    /**
     * Erstellt den Controller mit dem benötigten LoanRequestService.
     *
     * @param loanRequestService Service für Ausleihanfragen
     */
    public LoanRequestController(
            LoanRequestService loanRequestService) {
        this.loanRequestService = loanRequestService;
    }

    /**
     * Erstellt eine neue Ausleihanfrage.
     *
     * @param request Daten der Ausleihanfrage
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Die erstellte Ausleihanfrage
     */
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

    /**
     * Ruft alle eingegangenen Ausleihanfragen des angemeldeten Users ab.
     *
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Liste der eingegangenen Ausleihanfragen
     */
    @GetMapping("/received")
    public List<LoanRequestResponse> getReceivedRequests(
            Authentication authentication) {

        return loanRequestService.getReceivedRequests(
            authentication.getName()
        );
    }

    /**
     * Ruft alle vom angemeldeten User gesendeten Ausleihanfragen ab.
     *
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Liste der gesendeten Ausleihanfragen
     */
    @GetMapping("/sent")
    public List<LoanRequestResponse> getSentRequests(
            Authentication authentication) {

        return loanRequestService.getSentRequests(
            authentication.getName()
        );
    }

    /**
     * Nimmt eine eingegangene Ausleihanfrage an.
     *
     * @param id ID der Ausleihanfrage
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Die aktualisierte Ausleihanfrage
     */
    @PatchMapping("/{id}/accept")
    public LoanRequestResponse acceptRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.acceptRequest(
            authentication.getName(),
            id
        );
    }

    /**
     * Lehnt eine eingegangene Ausleihanfrage ab.
     *
     * @param id ID der Ausleihanfrage
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Die aktualisierte Ausleihanfrage
     */
    @PatchMapping("/{id}/reject")
    public LoanRequestResponse rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.rejectRequest(
            authentication.getName(),
            id
        );
    }

    /**
     * Bestätigt die Rückgabe eines ausgeliehenen Items.
     *
     * @param id ID der Ausleihanfrage
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Die aktualisierte Ausleihanfrage
     */
    @PatchMapping("/{id}/return")
    public LoanRequestResponse confirmReturn(
            @PathVariable Long id,
            Authentication authentication) {

        return loanRequestService.confirmReturn(
            authentication.getName(),
            id
        );
    }

    /**
     * Storniert eine eigene Ausleihanfrage.
     *
     * @param id ID der Ausleihanfrage
     * @param authentication Authentifizierung des angemeldeten Users
     * @return Die aktualisierte Ausleihanfrage
     */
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