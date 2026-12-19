package com.example.backend.friend;

import com.example.backend.friend.dto.FriendRequest;
import com.example.backend.friend.dto.FriendshipResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(
            FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    @PostMapping("/requests")
    public FriendshipResponse sendRequest(
            @Valid @RequestBody FriendRequest request,
            Authentication authentication) {

        return friendshipService.sendRequest(
            authentication.getName(),
            request.receiverId()
        );
    }

    @GetMapping("/requests/received")
    public List<FriendshipResponse> getReceivedRequests(
            Authentication authentication) {

        return friendshipService.getReceivedRequests(
            authentication.getName()
        );
    }

    @GetMapping("/requests/sent")
    public List<FriendshipResponse> getSentRequests(
            Authentication authentication) {

        return friendshipService.getSentRequests(
            authentication.getName()
        );
    }

    @PatchMapping("/requests/{id}/accept")
    public FriendshipResponse acceptRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return friendshipService.acceptRequest(
            authentication.getName(),
            id
        );
    }

    @PatchMapping("/requests/{id}/reject")
    public FriendshipResponse rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return friendshipService.rejectRequest(
            authentication.getName(),
            id
        );
    }

    @GetMapping
    public List<FriendUserResponse> getFriends(
            Authentication authentication) {

        return friendshipService.getFriends(
            authentication.getName()
        );
    }
    @GetMapping("/relationships")
    public List<FriendshipResponse> getFriendships(
            Authentication authentication) {

        return friendshipService.getFriendships(
                authentication.getName()
        );
    }
    @DeleteMapping("/{id}")
    public void removeFriendship(
            @PathVariable Long id,
            Authentication authentication) {

        friendshipService.removeFriendship(
            authentication.getName(),
            id
        );
    }
}