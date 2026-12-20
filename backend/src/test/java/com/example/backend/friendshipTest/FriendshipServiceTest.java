package com.example.backend.friendshipTest;

import com.example.backend.friend.*;
import com.example.backend.friend.dto.FriendUserResponse;
import com.example.backend.friend.dto.FriendshipResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testet die Geschäftslogik des FriendshipService mit gemockten Repositories.
 */
@ExtendWith(MockitoExtension.class)
class FriendshipServiceTest {

    @Mock private FriendshipRepository friendshipRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private FriendshipService friendshipService;

    private static final String EMAIL = "anna@test.de";

    /** Erstellt einen Testbenutzer mit vorgegebener ID, Name und E-Mail. */
    private User user(Long id, String username, String email) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUsername(username);
        user.setEmail(email);
        return user;
    }

    /** Erstellt eine Testfreundschaft mit vorgegebenem Status. */
    private Friendship friendship(Long id, User requester, User receiver,
                                  FriendshipStatus status) {
        Friendship friendship = new Friendship();
        ReflectionTestUtils.setField(friendship, "id", id);
        friendship.setRequester(requester);
        friendship.setReceiver(receiver);
        friendship.setStatus(status);
        return friendship;
    }

    /** Prüft das erfolgreiche Senden einer Freundschaftsanfrage. */
    @Test
    void shouldSendFriendRequest() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(userRepository.findById(2L)).thenReturn(Optional.of(ben));
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.ACCEPTED))
                .thenReturn(Optional.empty());
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.PENDING))
                .thenReturn(Optional.empty());
        when(friendshipRepository.save(any())).thenAnswer(inv -> {
            Friendship f = inv.getArgument(0);
            ReflectionTestUtils.setField(f, "id", 5L);
            return f;
        });

        FriendshipResponse response = friendshipService.sendRequest(EMAIL, 2L);

        assertEquals(5L, response.id());
        assertEquals(FriendshipStatus.PENDING, response.status());
        assertEquals("anna", response.requester().username());
        assertEquals("ben", response.receiver().username());
        verify(friendshipRepository).save(any(Friendship.class));
    }

    /** Prüft, dass Anfragen von nicht vorhandenen Benutzern abgelehnt werden. */
    @Test
    void shouldRejectSendWhenRequesterDoesNotExist() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> friendshipService.sendRequest(EMAIL, 2L));
        verify(userRepository, never()).findById(anyLong());
        verifyNoInteractions(friendshipRepository);
    }

    /** Prüft, dass Anfragen an nicht vorhandene Benutzer abgelehnt werden. */
    @Test
    void shouldRejectSendWhenReceiverDoesNotExist() {
        User anna = user(1L, "anna", EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> friendshipService.sendRequest(EMAIL, 2L));
        verify(friendshipRepository, never()).save(any());
    }

    /** Prüft, dass ein Benutzer keine Anfrage an sich selbst senden kann. */
    @Test
    void shouldRejectSendingRequestToSelf() {
        User anna = user(1L, "anna", EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(userRepository.findById(1L)).thenReturn(Optional.of(anna));
        assertThrows(RuntimeException.class, () -> friendshipService.sendRequest(EMAIL, 1L));
        verifyNoInteractions(friendshipRepository);
    }

    /** Prüft, dass keine zweite Anfrage bei bestehender Freundschaft gesendet wird. */
    @Test
    void shouldRejectDuplicateAcceptedFriendship() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(userRepository.findById(2L)).thenReturn(Optional.of(ben));
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.ACCEPTED))
                .thenReturn(Optional.of(friendship(1L, anna, ben, FriendshipStatus.ACCEPTED)));

        assertThrows(RuntimeException.class, () -> friendshipService.sendRequest(EMAIL, 2L));
        verify(friendshipRepository, never()).save(any());
    }

    /** Prüft, dass keine doppelte offene Freundschaftsanfrage gesendet wird. */
    @Test
    void shouldRejectDuplicatePendingRequest() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(userRepository.findById(2L)).thenReturn(Optional.of(ben));
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.ACCEPTED))
                .thenReturn(Optional.empty());
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.PENDING))
                .thenReturn(Optional.of(friendship(1L, anna, ben, FriendshipStatus.PENDING)));

        assertThrows(RuntimeException.class, () -> friendshipService.sendRequest(EMAIL, 2L));
        verify(friendshipRepository, never()).save(any());
    }

    /** Prüft das erfolgreiche Annehmen einer offenen Freundschaftsanfrage. */
    @Test
    void shouldAcceptFriendRequest() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Friendship f = friendship(7L, ben, anna, FriendshipStatus.PENDING);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByIdAndReceiver(7L, anna)).thenReturn(Optional.of(f));

        FriendshipResponse response = friendshipService.acceptRequest(EMAIL, 7L);

        assertEquals(FriendshipStatus.ACCEPTED, response.status());
        assertNotNull(f.getRespondedAt());
    }

    /** Prüft, dass eine nicht vorhandene Anfrage nicht angenommen werden kann. */
    @Test
    void shouldRejectAcceptWhenRequestMissing() {
        User anna = user(1L, "anna", EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByIdAndReceiver(7L, anna)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> friendshipService.acceptRequest(EMAIL, 7L));
    }

    /** Prüft, dass nur offene Freundschaftsanfragen angenommen werden können. */
    @Test
    void shouldRejectAcceptWhenNotPending() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByIdAndReceiver(7L, anna))
                .thenReturn(Optional.of(friendship(7L, ben, anna, FriendshipStatus.ACCEPTED)));
        assertThrows(RuntimeException.class, () -> friendshipService.acceptRequest(EMAIL, 7L));
    }

    /** Prüft das erfolgreiche Ablehnen einer offenen Freundschaftsanfrage. */
    @Test
    void shouldRejectFriendRequest() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Friendship f = friendship(7L, ben, anna, FriendshipStatus.PENDING);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByIdAndReceiver(7L, anna)).thenReturn(Optional.of(f));

        FriendshipResponse response = friendshipService.rejectRequest(EMAIL, 7L);

        assertEquals(FriendshipStatus.REJECTED, response.status());
        assertNotNull(f.getRespondedAt());
    }

    /** Prüft, dass nur offene Freundschaftsanfragen abgelehnt werden können. */
    @Test
    void shouldRejectRejectWhenNotPending() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByIdAndReceiver(7L, anna))
                .thenReturn(Optional.of(friendship(7L, ben, anna, FriendshipStatus.REJECTED)));
        assertThrows(RuntimeException.class, () -> friendshipService.rejectRequest(EMAIL, 7L));
    }

    /** Prüft, ob empfangene offene Freundschaftsanfragen zurückgegeben werden. */
    @Test
    void shouldReturnReceivedRequests() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByReceiverAndStatus(anna, FriendshipStatus.PENDING))
                .thenReturn(List.of(friendship(3L, ben, anna, FriendshipStatus.PENDING)));
        List<FriendshipResponse> result = friendshipService.getReceivedRequests(EMAIL);
        assertEquals(1, result.size());
        assertEquals("ben", result.get(0).requester().username());
    }

    /** Prüft, ob gesendete offene Freundschaftsanfragen zurückgegeben werden. */
    @Test
    void shouldReturnSentRequests() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findByRequesterAndStatus(anna, FriendshipStatus.PENDING))
                .thenReturn(List.of(friendship(3L, anna, ben, FriendshipStatus.PENDING)));
        List<FriendshipResponse> result = friendshipService.getSentRequests(EMAIL);
        assertEquals(1, result.size());
        assertEquals("ben", result.get(0).receiver().username());
    }

    /** Prüft den Abruf von Freunden, wenn der aktuelle Benutzer die Anfrage gestellt hat. */
    @Test
    void shouldReturnFriendsWhenCurrentUserIsRequester() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findAllFriends(anna, FriendshipStatus.ACCEPTED))
                .thenReturn(List.of(friendship(3L, anna, ben, FriendshipStatus.ACCEPTED)));
        List<FriendUserResponse> result = friendshipService.getFriends(EMAIL);
        assertEquals(List.of(new FriendUserResponse(2L, "ben")), result);
    }

    /** Prüft den Abruf von Freunden, wenn der aktuelle Benutzer die Anfrage erhalten hat. */
    @Test
    void shouldReturnFriendsWhenCurrentUserIsReceiver() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findAllFriends(anna, FriendshipStatus.ACCEPTED))
                .thenReturn(List.of(friendship(3L, ben, anna, FriendshipStatus.ACCEPTED)));
        List<FriendUserResponse> result = friendshipService.getFriends(EMAIL);
        assertEquals(List.of(new FriendUserResponse(2L, "ben")), result);
    }

    /** Prüft, ob eine Freundschaft unabhängig von der Richtung erkannt wird. */
    @Test
    void shouldCheckFriendshipInBothDirectionsThroughRepository() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.ACCEPTED))
                .thenReturn(Optional.of(friendship(1L, ben, anna, FriendshipStatus.ACCEPTED)));
        assertTrue(friendshipService.areFriends(anna, ben));
    }

    /** Prüft, dass bei fehlender Freundschaft false zurückgegeben wird. */
    @Test
    void shouldReturnFalseWhenUsersAreNotFriends() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(friendshipRepository.findRelationship(anna, ben, FriendshipStatus.ACCEPTED))
                .thenReturn(Optional.empty());
        assertFalse(friendshipService.areFriends(anna, ben));
    }

    /** Prüft das Entfernen einer Freundschaft durch den Anfragenden. */
    @Test
    void shouldRemoveAcceptedFriendshipAsRequester() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Friendship f = friendship(8L, anna, ben, FriendshipStatus.ACCEPTED);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findById(8L)).thenReturn(Optional.of(f));

        friendshipService.removeFriendship(EMAIL, 8L);

        verify(friendshipRepository).delete(f);
    }

    /** Prüft das Entfernen einer Freundschaft durch den Empfänger. */
    @Test
    void shouldRemoveAcceptedFriendshipAsReceiver() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        Friendship f = friendship(8L, ben, anna, FriendshipStatus.ACCEPTED);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findById(8L)).thenReturn(Optional.of(f));

        friendshipService.removeFriendship(EMAIL, 8L);

        verify(friendshipRepository).delete(f);
    }

    /** Prüft, dass eine nicht vorhandene Freundschaft nicht entfernt werden kann. */
    @Test
    void shouldRejectRemoveWhenFriendshipMissing() {
        User anna = user(1L, "anna", EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findById(8L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> friendshipService.removeFriendship(EMAIL, 8L));
        verify(friendshipRepository, never()).delete(any());
    }

    /** Prüft, dass unbeteiligte Benutzer keine Freundschaft entfernen können. */
    @Test
    void shouldRejectRemoveByUnrelatedUser() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        User clara = user(3L, "clara", "clara@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findById(8L))
                .thenReturn(Optional.of(friendship(8L, ben, clara, FriendshipStatus.ACCEPTED)));
        assertThrows(RuntimeException.class, () -> friendshipService.removeFriendship(EMAIL, 8L));
        verify(friendshipRepository, never()).delete(any());
    }

    /** Prüft, dass nur angenommene Freundschaften entfernt werden können. */
    @Test
    void shouldRejectRemoveWhenFriendshipNotAccepted() {
        User anna = user(1L, "anna", EMAIL);
        User ben = user(2L, "ben", "ben@test.de");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(anna));
        when(friendshipRepository.findById(8L))
                .thenReturn(Optional.of(friendship(8L, anna, ben, FriendshipStatus.PENDING)));
        assertThrows(RuntimeException.class, () -> friendshipService.removeFriendship(EMAIL, 8L));
        verify(friendshipRepository, never()).delete(any());
    }
}