package com.example.backend.friend;

import com.example.backend.friend.dto.FriendRequest;
import com.example.backend.friend.dto.FriendshipResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-Controller für Freundschaftsanfragen und Freundschaften.
 * Stellt die Endpunkte bereit und delegiert die Verarbeitung an den FriendshipService.
 */
@RestController
@RequestMapping("/api/friends")
public class FriendshipController {

    private final FriendshipService friendshipService;

    public FriendshipController(
            FriendshipService friendshipService) {
        this.friendshipService = friendshipService;
    }

    /** Sendet eine Freundschaftsanfrage an den angegebenen Benutzer. */
    @PostMapping("/requests")
    public FriendshipResponse sendRequest(
            @Valid @RequestBody FriendRequest request,
            Authentication authentication) {

        return friendshipService.sendRequest(
            authentication.getName(),
            request.receiverId()
        );
    }

    /** Gibt alle empfangenen Freundschaftsanfragen des angemeldeten Benutzers zurück. */
    @GetMapping("/requests/received")
    public List<FriendshipResponse> getReceivedRequests(
            Authentication authentication) {

        return friendshipService.getReceivedRequests(
            authentication.getName()
        );
    }

    /** Gibt alle vom angemeldeten Benutzer gesendeten Freundschaftsanfragen zurück. */
    @GetMapping("/requests/sent")
    public List<FriendshipResponse> getSentRequests(
            Authentication authentication) {

        return friendshipService.getSentRequests(
            authentication.getName()
        );
    }

    /** Nimmt eine empfangene Freundschaftsanfrage anhand ihrer ID an. */
    @PatchMapping("/requests/{id}/accept")
    public FriendshipResponse acceptRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return friendshipService.acceptRequest(
            authentication.getName(),
            id
        );
    }

    /** Lehnt eine empfangene Freundschaftsanfrage anhand ihrer ID ab. */
    @PatchMapping("/requests/{id}/reject")
    public FriendshipResponse rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        return friendshipService.rejectRequest(
            authentication.getName(),
            id
        );
    }

    /** Gibt alle Freunde des angemeldeten Benutzers zurück. */
    @GetMapping
    public List<FriendUserResponse> getFriends(
            Authentication authentication) {

        return friendshipService.getFriends(
            authentication.getName()
        );
    }

    /** Gibt alle Freundschaftsbeziehungen des angemeldeten Benutzers zurück. */
    @GetMapping("/relationships")
    public List<FriendshipResponse> getFriendships(
            Authentication authentication) {

        return friendshipService.getFriendships(
                authentication.getName()
        );
    }

    /** Entfernt eine bestehende Freundschaft anhand ihrer ID. */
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