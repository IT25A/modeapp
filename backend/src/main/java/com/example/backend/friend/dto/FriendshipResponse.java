package com.example.backend.friend.dto;

import com.example.backend.friend.FriendshipStatus;

import java.time.LocalDateTime;

public record FriendshipResponse(
    Long id,
    FriendUserResponse requester,
    FriendUserResponse receiver,
    FriendshipStatus status,
    LocalDateTime createdAt
) {}