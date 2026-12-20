package com.example.backend.friendshipTest;

import com.example.backend.friend.FriendshipController;
import com.example.backend.friend.FriendshipService;
import com.example.backend.friend.dto.FriendRequest;
import com.example.backend.friend.dto.FriendUserResponse;
import com.example.backend.friend.dto.FriendshipResponse;
import com.example.backend.friend.FriendshipStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testet die Endpunkte des FriendshipController mit einem gemockten FriendshipService.
 */
@ExtendWith(MockitoExtension.class)
class FriendshipControllerTest {

    @Mock private FriendshipService friendshipService;
    @Mock private Authentication authentication;
    @InjectMocks private FriendshipController controller;

    /** Erstellt eine Beispiel-Freundschaft für die Tests. */
    private FriendshipResponse response() {
        return new FriendshipResponse(1L,
                new FriendUserResponse(2L, "ben"),
                new FriendUserResponse(1L, "anna"),
                FriendshipStatus.PENDING, LocalDateTime.now());
    }

    /** Prüft, ob eine Freundschaftsanfrage erfolgreich gesendet wird. */
    @Test
    void shouldSendRequest() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.sendRequest("anna@test.de", 2L)).thenReturn(response());
        assertEquals(1L, controller.sendRequest(new FriendRequest(2L), authentication).id());
    }

    /** Prüft, ob empfangene Freundschaftsanfragen abgerufen werden. */
    @Test
    void shouldGetReceivedRequests() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.getReceivedRequests("anna@test.de")).thenReturn(List.of(response()));
        assertEquals(1, controller.getReceivedRequests(authentication).size());
    }

    /** Prüft, ob gesendete Freundschaftsanfragen abgerufen werden. */
    @Test
    void shouldGetSentRequests() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.getSentRequests("anna@test.de")).thenReturn(List.of(response()));
        assertEquals(1, controller.getSentRequests(authentication).size());
    }

    /** Prüft, ob eine Freundschaftsanfrage angenommen wird. */
    @Test
    void shouldAcceptRequest() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.acceptRequest("anna@test.de", 1L)).thenReturn(response());
        assertEquals(1L, controller.acceptRequest(1L, authentication).id());
    }

    /** Prüft, ob eine Freundschaftsanfrage abgelehnt wird. */
    @Test
    void shouldRejectRequest() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.rejectRequest("anna@test.de", 1L)).thenReturn(response());
        assertEquals(1L, controller.rejectRequest(1L, authentication).id());
    }

    /** Prüft, ob die Freundesliste abgerufen wird. */
    @Test
    void shouldGetFriends() {
        when(authentication.getName()).thenReturn("anna@test.de");
        when(friendshipService.getFriends("anna@test.de"))
                .thenReturn(List.of(new FriendUserResponse(2L, "ben")));
        assertEquals(1, controller.getFriends(authentication).size());
    }

    /** Prüft, ob eine bestehende Freundschaft entfernt wird. */
    @Test
    void shouldRemoveFriendship() {
        when(authentication.getName()).thenReturn("anna@test.de");
        controller.removeFriendship(1L, authentication);
        verify(friendshipService).removeFriendship("anna@test.de", 1L);
    }
}