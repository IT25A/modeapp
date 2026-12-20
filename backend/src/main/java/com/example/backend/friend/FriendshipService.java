package com.example.backend.friend;

import com.example.backend.friend.dto.*;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service für die Verwaltung von Freundschaftsanfragen und Freundschaften.
 * Übernimmt die Geschäftslogik und nutzt das FriendshipRepository sowie
 * das UserRepository für den Datenzugriff.
 */
@Service
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendshipService(
            FriendshipRepository friendshipRepository,
            UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    /** Sucht einen Benutzer anhand seiner E-Mail-Adresse. */
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("User not found")
            );
    }

    /**
     * Erstellt eine neue Freundschaftsanfrage.
     * Prüft, ob der Empfänger existiert und noch keine entsprechende
     * Freundschaft oder offene Anfrage besteht.
     */
    @Transactional
    public FriendshipResponse sendRequest(
            String currentEmail,
            Long receiverId) {

        User requester = getUserByEmail(currentEmail);

        User receiver = userRepository.findById(receiverId)
            .orElseThrow(() ->
                new RuntimeException("Receiver not found")
            );

        if (requester.getId().equals(receiver.getId())) {
            throw new RuntimeException(
                "You cannot send a friend request to yourself"
            );
        }

        boolean alreadyExists =
            friendshipRepository.findRelationship(
                requester,
                receiver,
                FriendshipStatus.ACCEPTED
            ).isPresent()
            ||
            friendshipRepository.findRelationship(
                requester,
                receiver,
                FriendshipStatus.PENDING
            ).isPresent();

        if (alreadyExists) {
            throw new RuntimeException(
                "Friendship or pending request already exists"
            );
        }

        Friendship friendship = new Friendship();
        friendship.setRequester(requester);
        friendship.setReceiver(receiver);
        friendship.setStatus(FriendshipStatus.PENDING);

        return toResponse(friendshipRepository.save(friendship));
    }

    /**
     * Nimmt eine empfangene Freundschaftsanfrage an.
     * Setzt den Status auf ACCEPTED und speichert den Antwortzeitpunkt.
     */
    @Transactional
    public FriendshipResponse acceptRequest(
            String currentEmail,
            Long friendshipId) {

        User currentUser = getUserByEmail(currentEmail);

        Friendship friendship =
            friendshipRepository.findByIdAndReceiver(
                friendshipId,
                currentUser
            ).orElseThrow(() ->
                new RuntimeException("Friend request not found")
            );

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException(
                "Friend request is not pending"
            );
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setRespondedAt(LocalDateTime.now());

        return toResponse(friendship);
    }

    /**
     * Lehnt eine empfangene Freundschaftsanfrage ab.
     * Setzt den Status auf REJECTED und speichert den Antwortzeitpunkt.
     */
    @Transactional
    public FriendshipResponse rejectRequest(
            String currentEmail,
            Long friendshipId) {

        User currentUser = getUserByEmail(currentEmail);

        Friendship friendship =
            friendshipRepository.findByIdAndReceiver(
                friendshipId,
                currentUser
            ).orElseThrow(() ->
                new RuntimeException("Friend request not found")
            );

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException(
                "Friend request is not pending"
            );
        }

        friendship.setStatus(FriendshipStatus.REJECTED);
        friendship.setRespondedAt(LocalDateTime.now());

        return toResponse(friendship);
    }

    /** Gibt alle offenen Freundschaftsanfragen des angemeldeten Benutzers zurück. */
    @Transactional(readOnly = true)
    public List<FriendshipResponse> getReceivedRequests(
            String currentEmail) {

        User user = getUserByEmail(currentEmail);

        return friendshipRepository
            .findByReceiverAndStatus(
                user,
                FriendshipStatus.PENDING
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /** Gibt alle offenen Freundschaftsanfragen zurück, die der Benutzer gesendet hat. */
    @Transactional(readOnly = true)
    public List<FriendshipResponse> getSentRequests(
            String currentEmail) {

        User user = getUserByEmail(currentEmail);

        return friendshipRepository
            .findByRequesterAndStatus(
                user,
                FriendshipStatus.PENDING
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /**
     * Gibt alle Freunde eines Benutzers zurück.
     * Ermittelt jeweils den anderen Benutzer der akzeptierten Freundschaft.
     */
    @Transactional(readOnly = true)
    public List<FriendUserResponse> getFriends(String currentEmail) {

        User user = getUserByEmail(currentEmail);

        return friendshipRepository.findAllFriends(
            user,
            FriendshipStatus.ACCEPTED
        ).stream()
            .map(f -> {
                User friend = f.getRequester().getId().equals(user.getId())
                    ? f.getReceiver()
                    : f.getRequester();

                return new FriendUserResponse(
                    friend.getId(),
                    friend.getUsername()
                );
            })
            .toList();
    }

    /** Prüft, ob zwischen zwei Benutzern eine akzeptierte Freundschaft besteht. */
    @Transactional(readOnly = true)
    public boolean areFriends(User user1, User user2) {

        return friendshipRepository.findRelationship(
            user1,
            user2,
            FriendshipStatus.ACCEPTED
        ).isPresent();
    }

    /**
     * Wandelt eine Friendship-Entity in eine FriendshipResponse um.
     * Gibt die relevanten Informationen beider Benutzer und den Status zurück.
     */
    private FriendshipResponse toResponse(Friendship friendship) {

        return new FriendshipResponse(
            friendship.getId(),

            new FriendUserResponse(
                friendship.getRequester().getId(),
                friendship.getRequester().getUsername()
            ),

            new FriendUserResponse(
                friendship.getReceiver().getId(),
                friendship.getReceiver().getUsername()
            ),

            friendship.getStatus(),
            friendship.getCreatedAt()
        );
    }

    /**
     * Entfernt eine bestehende Freundschaft.
     * Prüft zuvor, ob der angemeldete Benutzer beteiligt ist und
     * die Freundschaft den Status ACCEPTED hat.
     */
    @Transactional
    public void removeFriendship(
            String currentEmail,
            Long friendshipId) {

        User currentUser = getUserByEmail(currentEmail);

        Friendship friendship = friendshipRepository
            .findById(friendshipId)
            .orElseThrow(() ->
                new RuntimeException("Friendship not found")
            );

        boolean isRequester =
            friendship.getRequester().getId()
                .equals(currentUser.getId());

        boolean isReceiver =
            friendship.getReceiver().getId()
                .equals(currentUser.getId());

        if (!isRequester && !isReceiver) {
            throw new RuntimeException(
                "You are not part of this friendship"
            );
        }

        if (friendship.getStatus() != FriendshipStatus.ACCEPTED) {
            throw new RuntimeException(
                "Friendship is not accepted"
            );
        }

        friendshipRepository.delete(friendship);
    }

    /** Gibt alle akzeptierten Freundschaften des angemeldeten Benutzers zurück. */
    @Transactional(readOnly = true)
    public List<FriendshipResponse> getFriendships(
            String currentEmail) {

        User user = getUserByEmail(currentEmail);

        return friendshipRepository.findAllFriends(
                user,
                FriendshipStatus.ACCEPTED
        ).stream()
        .map(this::toResponse)
        .toList();
    }
}