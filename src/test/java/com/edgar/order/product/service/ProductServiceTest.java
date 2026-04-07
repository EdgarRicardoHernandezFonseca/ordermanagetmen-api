package com.edgar.order.product.service;

import com.edgar.order.common.exception.ProductNotFoundException;
import com.edgar.order.product.dto.CreateProductRequest;
import com.edgar.order.product.entity.Product;
import com.edgar.order.product.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product product;

    @BeforeEach
    void setup() {
        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(BigDecimal.valueOf(1000))
                .stock(10)
                .build();
    }

    // ✅ CREATE
    @Test
    void shouldCreateProduct() {

        CreateProductRequest request = new CreateProductRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.valueOf(1000));
        request.setStock(10);

        when(repository.save(any(Product.class)))
                .thenReturn(product);

        var response = service.create(request);

        assertNotNull(response);
        assertEquals("Laptop", response.getName());
        assertEquals(10, response.getStock());

        verify(repository).save(any(Product.class));
    }

    // ✅ GET ENTITY SUCCESS
    @Test
    void shouldReturnProductEntity() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(product));

        var result = service.getEntity(1L);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
    }

    // ❌ NOT FOUND
    @Test
    void shouldThrowWhenProductNotFound() {

        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> service.getEntity(1L));
    }

    // ✅ GET ALL
    @Test
    void shouldReturnAllProducts() {

        when(repository.findAll())
                .thenReturn(List.of(product));

        var result = service.getAll();

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
    }
}