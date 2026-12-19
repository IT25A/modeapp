package com.example.backend.user;

import com.example.backend.user.dto.UserResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse getMyProfile(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName());
    }

    @GetMapping("/search")
    public List<FriendUserResponse> searchUsers(
            @RequestParam String username,
            Authentication authentication) {

        return userService.searchUsers(
                authentication.getName(),
                username
        );
    }
}