package com.example.backend.user;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.user.dto.UserResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }

    @Transactional(readOnly = true)
    public List<FriendUserResponse> searchUsers(
            String currentEmail,
            String username) {

        if (username == null || username.isBlank()) {
            return List.of();
        }

        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return userRepository
                .findTop10ByUsernameContainingIgnoreCase(username.trim())
                .stream()
                .filter(user -> !user.getId().equals(currentUser.getId()))
                .map(user -> new FriendUserResponse(
                        user.getId(),
                        user.getUsername()
                ))
                .toList();
    }
}