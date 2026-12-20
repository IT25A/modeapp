package com.example.backend.friend;

/**
 * Mögliche Status einer Freundschaftsanfrage.
 */
public enum FriendshipStatus {
    PENDING,  // Anfrage wurde gesendet und wartet auf eine Antwort.
    ACCEPTED, // Anfrage wurde angenommen.
    REJECTED  // Anfrage wurde abgelehnt.
}