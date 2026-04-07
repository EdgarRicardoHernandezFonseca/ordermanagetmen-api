package com.edgar.order.user.repository;

import com.edgar.order.enums.Role;
import com.edgar.order.user.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    // ✅ SAVE + FIND
    @Test
    void shouldFindByUsername() {

        User user = User.builder()
                .username("edgar")
                .password("1234")
                .role(Role.USER)
                .build();

        repository.save(user);

        Optional<User> result = repository.findByUsername("edgar");

        assertTrue(result.isPresent());
        assertEquals("edgar", result.get().getUsername());
    }

    // ❌ NOT FOUND
    @Test
    void shouldReturnEmptyWhenUserNotFound() {

        Optional<User> result = repository.findByUsername("unknown");

        assertTrue(result.isEmpty());
    }

    // 🔥 OPCIONAL PRO (constraint unique)
    @Test
    void shouldFailWhenUsernameIsDuplicated() {

        User user1 = User.builder()
                .username("edgar")
                .password("1234")
                .role(Role.USER)
                .build();

        User user2 = User.builder()
                .username("edgar")
                .password("5678")
                .role(Role.USER)
                .build();

        repository.save(user1);

        assertThrows(Exception.class, () -> {
            repository.saveAndFlush(user2);
        });
    }
}