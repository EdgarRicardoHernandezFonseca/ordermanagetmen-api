package com.edgar.order.order.repository;

import com.edgar.order.order.entity.Order;
import com.edgar.order.order.entity.OrderStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldSaveOrder() {

        Order order = Order.builder()
                .createdAt(LocalDateTime.now())
                .status(OrderStatus.CREATED)
                .totalAmount(BigDecimal.valueOf(100))
                .build();

        Order saved = orderRepository.save(order);

        assertNotNull(saved.getId());
        assertEquals(OrderStatus.CREATED, saved.getStatus());
    }
}