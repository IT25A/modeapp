package com.example.backend.userTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.backend.user.CustomUserDetailsService;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

/**
 * Tests the loading of user details for Spring Security.
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;


    // =========================
    // loadUserByUsername()
    // =========================

    @Test
    void shouldReturnUserDetailsWhenEmailExists() {

        // Arrange
        String email = "test@example.com";
        String password = "encodedPassword123";

        when(user.getEmail()).thenReturn(email);
        when(user.getPassword()).thenReturn(password);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(email);

        // Assert
        assertNotNull(userDetails);
        assertEquals(email, userDetails.getUsername());
        assertEquals(password, userDetails.getPassword());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldAssignUserRoleWhenUserIsFound() {

        // Arrange
        String email = "test@example.com";

        when(user.getEmail()).thenReturn(email);
        when(user.getPassword()).thenReturn("encodedPassword123");

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        // Act
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(email);

        // Assert
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));

        assertEquals(1, userDetails.getAuthorities().size());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldThrowUsernameNotFoundExceptionWhenEmailDoesNotExist() {

        // Arrange
        String email = "unknown@example.com";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        // Act
        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername(email)
        );

        // Assert
        assertEquals("User not found: " + email, exception.getMessage());

        verify(userRepository).findByEmail(email);
        verifyNoInteractions(user);
    }
}