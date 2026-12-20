package com.example.backend.lending.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request-DTO zum Erstellen einer Ausleihanfrage.
 */
public record CreateLoanRequest(

    /** ID des auszuleihenden Items. */
    @NotNull
    Long itemId,

    /** Gewünschtes Rückgabedatum, darf nicht in der Vergangenheit liegen. */
    @NotNull
    @FutureOrPresent
    LocalDate requestedUntil
) {}