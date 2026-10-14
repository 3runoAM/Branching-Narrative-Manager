package com.brunoam.branching_narrative_manager.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceCustomTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceCustom userService;

    private Users getUser() {
        Users user = new Users();
        user.setId(UUID.fromString("6120665c-9aee-431a-9818-d9c361633747"));
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        return  user;
    }

    private UserDetails getUserDetails() {
        Users user = getUser();
        return User.withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    @Nested
    class loadUserByUsername {
        @Test
        @DisplayName("Should load user details by username when user exists")
        void shouldLoadUserDetailsByUsername_WhenUserExists() {
            Users user = getUser();

            when(userRepository.findByEmail(user.getEmail())).thenReturn(java.util.Optional.of(user));

            UserDetails resultado = userService.loadUserByUsername(user.getEmail());

            assertEquals(getUserDetails(), resultado);
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user does not exist")
        void shouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {
            when(userRepository.findByEmail("email@email.com")).thenReturn(java.util.Optional.empty());

            var exception = assertThrows(UsernameNotFoundException.class, () -> {
                userService.loadUserByUsername("email@email.com");
            });

            assertEquals("User not found with email: email@email.com", exception.getMessage());
        }
    }
}