package com.example.backend.lending.dto;

import com.example.backend.lending.LoanStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response-DTO mit den Informationen zu einer Ausleihanfrage.
 */
public record LoanRequestResponse(
    Long id,
    Long itemId,
    String itemName,
    Long requesterId,
    String requesterUsername,
    Long ownerId,
    String ownerUsername,
    LoanStatus status,
    LocalDate requestedUntil,
    LocalDateTime createdAt,
    LocalDateTime acceptedAt,
    LocalDateTime returnedAt
) {}