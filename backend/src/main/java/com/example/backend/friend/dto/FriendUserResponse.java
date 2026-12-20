package com.example.backend.friend.dto;

/**
 * DTO für grundlegende Benutzerinformationen im Freundschaftsbereich.
 * Wird in FriendshipResponse für Absender und Empfänger verwendet.
 */
public record FriendUserResponse(

    Long id,

    String username

) {}