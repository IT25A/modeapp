
package com.example.backend.user;

import com.example.backend.user.dto.UserResponse;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Eigenes Profil abrufen
    @GetMapping("/me")
    public UserResponse getMyProfile(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName());
    }
}
