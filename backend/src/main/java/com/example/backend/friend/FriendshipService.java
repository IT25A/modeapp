package com.example.backend.friend;

import com.example.backend.friend.dto.*;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("User not found")
            );
    }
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
    @Transactional(readOnly = true)
    public boolean areFriends(User user1, User user2) {

        return friendshipRepository.findRelationship(
            user1,
            user2,
            FriendshipStatus.ACCEPTED
        ).isPresent();
    }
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