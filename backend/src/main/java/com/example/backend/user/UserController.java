package com.example.backend.user;

import com.example.backend.user.dto.UserResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-Controller für Benutzeranfragen.
 * Stellt Endpunkte zum Abrufen des eigenen Profils und zur Benutzersuche bereit.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    /**
     * Erstellt den Controller mit dem benötigten UserService.
     *
     * @param userService Service für die Benutzerverwaltung
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Ruft das Profil des aktuell angemeldeten Benutzers ab.
     *
     * @param authentication Authentifizierungsdaten des Benutzers
     * @return Profildaten des angemeldeten Benutzers
     */
    @GetMapping("/me")
    public UserResponse getMyProfile(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName());
    }

    /**
     * Sucht nach Benutzern anhand ihres Benutzernamens.
     *
     * @param username Gesuchter Benutzername
     * @param authentication Authentifizierungsdaten des Benutzers
     * @return Liste der gefundenen Benutzer
     */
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