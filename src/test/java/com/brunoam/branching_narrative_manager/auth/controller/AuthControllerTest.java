package com.brunoam.branching_narrative_manager.auth.controller;

import com.brunoam.branching_narrative_manager.auth.TokenService;
import com.brunoam.branching_narrative_manager.auth.dto.LoginRequest;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private TokenService tokenService;

    private final String API_URL = "/auth/login";

    private Users getUser() {
        Users user = new Users();
        user.setId(UUID.fromString("6120665c-9aee-431a-9818-d9c361633747"));
        user.setEmail("user@teste.com");
        user.setPassword("password123456");

        return  user;
    }

    private Authentication getAuthentication() {
        return new UsernamePasswordAuthenticationToken("user@teste.com",null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    private LoginRequest getLoginRequest() {
        return new LoginRequest("user@teste.com", "password123456");
    }


    @Test
    @DisplayName("Should return ok when login is successful")
    void shouldReturnOk_WhenLoginIsSuccessful() throws Exception {
        Users user = getUser();
        Authentication authentication = getAuthentication();
        LoginRequest loginRequest = getLoginRequest();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(tokenService.generate(authentication)).thenReturn("token.jwt.gerado");

        mockMvc.perform(post(API_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(loginRequest))
        ).andExpect(status().isOk());
    }


}
