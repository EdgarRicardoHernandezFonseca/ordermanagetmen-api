package com.edgar.order.auth.controller;

import com.edgar.order.security.jwt.JwtAuthenticationFilter;
import com.edgar.order.security.jwt.JwtService;
import com.edgar.order.user.entity.User;
import com.edgar.order.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

	@Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private PasswordEncoder passwordEncoder;
    
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ REGISTER TEST
    @Test
    void shouldRegisterUser() throws Exception {

        User user = new User();
        user.setUsername("edgar");
        user.setPassword("1234");

        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered"));

        verify(userRepository).save(any(User.class));
    }

    // ✅ LOGIN SUCCESS
    @Test
    void shouldLoginSuccessfully() throws Exception {

        User request = new User();
        request.setUsername("edgar");
        request.setPassword("1234");

        User dbUser = new User();
        dbUser.setUsername("edgar");
        dbUser.setPassword("encoded-password");

        when(userRepository.findByUsername("edgar"))
                .thenReturn(Optional.of(dbUser));

        when(passwordEncoder.matches("1234", "encoded-password"))
                .thenReturn(true);

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("fake-jwt-token");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("fake-jwt-token"));
    }

    // ❌ USER NOT FOUND
    @Test
    void shouldFailWhenUserNotFound() throws Exception {

        User request = new User();
        request.setUsername("unknown");
        request.setPassword("1234");

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    // ❌ INVALID PASSWORD
    @Test
    void shouldFailWhenPasswordIsInvalid() throws Exception {

        User request = new User();
        request.setUsername("edgar");
        request.setPassword("wrong");

        User dbUser = new User();
        dbUser.setUsername("edgar");
        dbUser.setPassword("encoded-password");

        when(userRepository.findByUsername("edgar"))
                .thenReturn(Optional.of(dbUser));

        when(passwordEncoder.matches("wrong", "encoded-password"))
                .thenReturn(false);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }
}