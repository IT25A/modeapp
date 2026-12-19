package com.example.backend.lending.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateLoanRequest(

    @NotNull
    Long itemId,

    @NotNull
    @FutureOrPresent
    LocalDate requestedUntil
) {}