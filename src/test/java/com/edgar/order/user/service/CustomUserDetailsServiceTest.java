package com.edgar.order.user.service;

import com.edgar.order.enums.Role;
import com.edgar.order.user.entity.User;
import com.edgar.order.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    private User user;

    @BeforeEach
    void setup() {
        user = User.builder()
                .id(1L)
                .username("edgar")
                .password("encoded-password")
                .role(Role.USER)
                .build();
    }

    // ✅ SUCCESS
    @Test
    void shouldLoadUserByUsername() {

        when(userRepository.findByUsername("edgar"))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername("edgar");

        assertNotNull(result);
        assertEquals("edgar", result.getUsername());
        assertEquals("encoded-password", result.getPassword());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    // ❌ USER NOT FOUND
    @Test
    void shouldThrowWhenUserNotFound() {

        when(userRepository.findByUsername("edgar"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> service.loadUserByUsername("edgar"));
    }
}