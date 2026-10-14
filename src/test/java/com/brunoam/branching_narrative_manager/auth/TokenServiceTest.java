package com.brunoam.branching_narrative_manager.auth;

import com.brunoam.branching_narrative_manager.user.UserRepository;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    private JwtEncoder jwtEncoder;

    @InjectMocks
    private TokenService tokenService;

    private Users getUser() {
        Users user = new Users();
        user.setId(UUID.fromString("6120665c-9aee-431a-9818-d9c361633747"));
        user.setEmail("user@email.com");
        user.setPassword("password123456");

        return  user;
    }

    private Authentication getAuthentication() {
        return new UsernamePasswordAuthenticationToken("user@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }


    @Nested
    class generate {
        @Test
        @DisplayName("Should generate token successfully when user exists")
        void shouldGenerateToken_WhenUserExists() {
            Users user = getUser();
            Authentication authentication = getAuthentication();
            Jwt jwt = mock(Jwt.class);

            when(jwt.getTokenValue()).thenReturn("token.jwt.gerado");
            when(userRepository.findByEmail("user@email.com")).thenReturn(Optional.of(user));
            when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

            when(userRepository.findByEmail("user@email.com")).thenReturn(Optional.of(user));

            String token = tokenService.generate(authentication);

            assertEquals("token.jwt.gerado", token);
            verify(userRepository).findByEmail("user@email.com");
            verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowException_WhenUserNotFound() {

            when(userRepository.findByEmail("user@email.com")).thenReturn(Optional.empty());

            var exception = assertThrows(IllegalStateException.class, () -> {
                tokenService.generate(getAuthentication());
            });

            assertEquals("User not found", exception.getMessage());
        }
    }
}
