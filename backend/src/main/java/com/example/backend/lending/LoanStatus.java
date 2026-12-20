package com.example.backend.lending;

/**
 * Definiert die möglichen Status einer Ausleihe.
 */
public enum LoanStatus {
    PENDING,
    ACTIVE,
    REJECTED,
    RETURNED,
    CANCELLED
}