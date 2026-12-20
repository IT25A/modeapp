package com.example.backend.friend;

import com.example.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository für den Zugriff auf Freundschaften und Freundschaftsanfragen.
 * Erweitert JpaRepository um zusätzliche Abfragen für Benutzer und Status.
 */
public interface FriendshipRepository
        extends JpaRepository<Friendship, Long> {

    /** Findet alle Freundschaftsanfragen eines Empfängers mit einem bestimmten Status. */
    List<Friendship> findByReceiverAndStatus(
        User receiver,
        FriendshipStatus status
    );

    /** Findet alle Freundschaftsanfragen eines Absenders mit einem bestimmten Status. */
    List<Friendship> findByRequesterAndStatus(
        User requester,
        FriendshipStatus status
    );

    /** Findet Freundschaften, bei denen einer der beiden Benutzer beteiligt ist und der Status übereinstimmt. */
    List<Friendship> findByStatusAndRequesterOrStatusAndReceiver(
        FriendshipStatus status1,
        User requester,
        FriendshipStatus status2,
        User receiver
    );

    /** Findet eine Freundschaftsanfrage anhand ihrer ID und des Empfängers. */
    Optional<Friendship> findByIdAndReceiver(
        Long id,
        User receiver
    );

    /** Prüft, ob zwischen zwei Benutzern eine Beziehung mit dem angegebenen Status besteht. */
    boolean existsByStatusAndRequesterAndReceiver(
        FriendshipStatus status,
        User requester,
        User receiver
    );

    /**
     * Findet eine Beziehung zwischen zwei Benutzern unabhängig von der Rollenverteilung.
     * Berücksichtigt dabei nur den angegebenen Status.
     */
    @Query("""
        SELECT f FROM Friendship f
        WHERE f.status = :status
        AND (
            (f.requester = :user1 AND f.receiver = :user2)
            OR
            (f.requester = :user2 AND f.receiver = :user1)
        )
    """)
    Optional<Friendship> findRelationship(
        @Param("user1") User user1,
        @Param("user2") User user2,
        @Param("status") FriendshipStatus status
    );

    /** Findet alle Freundschaften eines Benutzers mit dem angegebenen Status. */
    @Query("""
        SELECT f FROM Friendship f
        WHERE f.status = :status
        AND (f.requester = :user OR f.receiver = :user)
    """)
    List<Friendship> findAllFriends(
        @Param("user") User user,
        @Param("status") FriendshipStatus status
    );
}