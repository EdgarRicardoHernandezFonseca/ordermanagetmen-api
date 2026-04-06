package com.edgar.order.customer.repository;

import com.edgar.order.customer.entity.Customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository repository;

    @Test
    void shouldFindByName() {

        Customer c = Customer.builder()
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        repository.save(c);

        Page<Customer> result = repository
                .findByNameContainingIgnoreCase("edg", PageRequest.of(0, 10));

        assertFalse(result.isEmpty());
    }

    @Test
    void shouldFindByEmail() {

        Customer c = Customer.builder()
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        repository.save(c);

        Page<Customer> result = repository
                .findByEmailContainingIgnoreCase("test", PageRequest.of(0, 10));

        assertFalse(result.isEmpty());
    }

    @Test
    void shouldFindByNameAndEmail() {

        Customer c = Customer.builder()
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        repository.save(c);

        Page<Customer> result = repository
                .findByNameContainingIgnoreCaseAndEmailContainingIgnoreCase(
                        "edg", "test", PageRequest.of(0, 10));

        assertFalse(result.isEmpty());
    }
}