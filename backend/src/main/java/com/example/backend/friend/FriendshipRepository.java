package com.example.backend.friend;

import com.example.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository
        extends JpaRepository<Friendship, Long> {

    List<Friendship> findByReceiverAndStatus(
        User receiver,
        FriendshipStatus status
    );

    List<Friendship> findByRequesterAndStatus(
        User requester,
        FriendshipStatus status
    );

    List<Friendship> findByStatusAndRequesterOrStatusAndReceiver(
        FriendshipStatus status1,
        User requester,
        FriendshipStatus status2,
        User receiver
    );

    Optional<Friendship> findByIdAndReceiver(
        Long id,
        User receiver
    );

    boolean existsByStatusAndRequesterAndReceiver(
        FriendshipStatus status,
        User requester,
        User receiver
    );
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