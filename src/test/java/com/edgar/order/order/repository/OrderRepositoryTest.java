package com.edgar.order.order.repository;

import com.edgar.order.customer.entity.Customer;
import com.edgar.order.order.entity.Order;
import com.edgar.order.order.entity.OrderStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveOrder() {

        Customer customer = Customer.builder()
                .name("Test")
                .email("test@test.com")
                .build();

        // ✅ GUARDAR CUSTOMER PRIMERO
        Customer savedCustomer = entityManager.persist(customer);

        Order order = Order.builder()
                .createdAt(LocalDateTime.now())
                .status(OrderStatus.CREATED)
                .customer(savedCustomer)
                .totalAmount(BigDecimal.valueOf(100))
                .build();

        Order saved = orderRepository.save(order);

        assertNotNull(saved.getId());
        assertEquals(OrderStatus.CREATED, saved.getStatus());
    }
}