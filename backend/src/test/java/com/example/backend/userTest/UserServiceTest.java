package com.example.backend.userTest;

import com.example.backend.user.dto.UserResponse;
import com.example.backend.user.UserRepository;
import com.example.backend.user.UserService;
import com.example.backend.user.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests retrieving user information by email.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;


    // =========================
    // getUserByEmail()
    // =========================

    @Test
    void shouldReturnUserWhenEmailExists() {

        // Arrange
        String email = "test@example.com";

        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(user.getUsername()).thenReturn("testuser");
        when(user.getEmail()).thenReturn(email);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        // Act
        UserResponse response = userService.getUserByEmail(email);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("testuser", response.username());
        assertEquals(email, response.email());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldThrowNotFoundWhenEmailDoesNotExist() {

        // Arrange
        String email = "unknown@example.com";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserByEmail(email)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("404 NOT_FOUND \"User not found\"", exception.getMessage());

        verify(userRepository).findByEmail(email);
    }
}