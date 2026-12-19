package com.example.backend.friend.dto;

import jakarta.validation.constraints.NotNull;

public record FriendRequest(
    @NotNull
    Long receiverId
) {}