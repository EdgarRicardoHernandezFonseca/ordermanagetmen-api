package com.edgar.order.product.repository;

import com.edgar.order.product.entity.Product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository repository;

    @Test
    void shouldSaveProduct() {

        Product product = Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(1000))
                .stock(10)
                .build();

        Product saved = repository.save(product);

        assertNotNull(saved.getId());
        assertEquals("Laptop", saved.getName());
    }

    @Test
    void shouldFindByNameContainingIgnoreCase() {

        Product product = Product.builder()
                .name("Laptop Dell")
                .price(BigDecimal.valueOf(1000))
                .stock(10)
                .build();

        repository.save(product);

        Page<Product> result = repository
                .findByNameContainingIgnoreCase("dell", PageRequest.of(0, 10));

        assertFalse(result.isEmpty());
        assertEquals("Laptop Dell", result.getContent().get(0).getName());
    }
}