package com.example.backend.user;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.backend.user.dto.UserResponse;
import com.example.backend.friend.dto.FriendUserResponse;

import java.util.List;

/**
 * Service für die Benutzerverwaltung.
 * Übernimmt das Abrufen von Benutzerdaten und die Suche nach anderen Benutzern.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    /**
     * Erstellt den Service mit dem benötigten Repository.
     *
     * @param userRepository Repository für den Datenbankzugriff
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Ruft einen Benutzer anhand seiner E-Mail-Adresse ab.
     *
     * @param email E-Mail-Adresse des Benutzers
     * @return Profildaten des Benutzers
     * @throws ResponseStatusException wenn kein Benutzer gefunden wurde
     */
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

    /**
     * Sucht nach anderen Benutzern anhand ihres Benutzernamens.
     *
     * @param currentEmail E-Mail-Adresse des angemeldeten Benutzers
     * @param username Gesuchter Benutzername oder Teil davon
     * @return Liste der gefundenen Benutzer ohne den angemeldeten Benutzer
     * @throws ResponseStatusException wenn der angemeldete Benutzer nicht gefunden wurde
     */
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