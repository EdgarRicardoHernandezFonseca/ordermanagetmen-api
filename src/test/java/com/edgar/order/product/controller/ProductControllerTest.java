package com.edgar.order.product.controller;

import com.edgar.order.product.dto.CreateProductRequest;
import com.edgar.order.product.dto.ProductResponse;
import com.edgar.order.product.service.ProductService;
import com.edgar.order.security.jwt.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    // 🔴 IMPORTANTE (por tu SecurityConfig)
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ CREATE PRODUCT
    @Test
    void shouldCreateProduct() throws Exception {

        CreateProductRequest request = new CreateProductRequest();
        request.setName("Laptop");
        request.setPrice(BigDecimal.valueOf(1000));
        request.setStock(10);

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Laptop")
                .price(BigDecimal.valueOf(1000))
                .stock(10)
                .build();

        when(productService.create(any(CreateProductRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1000))
                .andExpect(jsonPath("$.stock").value(10));
    }

    // ✅ GET ALL PRODUCTS
    @Test
    void shouldReturnAllProducts() throws Exception {

        List<ProductResponse> products = List.of(
                ProductResponse.builder()
                        .id(1L)
                        .name("Laptop")
                        .price(BigDecimal.valueOf(1000))
                        .stock(10)
                        .build(),
                ProductResponse.builder()
                        .id(2L)
                        .name("Mouse")
                        .price(BigDecimal.valueOf(50))
                        .stock(100)
                        .build()
        );

        when(productService.getAll()).thenReturn(products);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Mouse"));
    }
    
    // ❌ INVALID REQUEST
    @Test
    void shouldFailWhenNameIsBlank() throws Exception {

        CreateProductRequest request = new CreateProductRequest();
        request.setName(""); // inválido
        request.setPrice(BigDecimal.valueOf(100));
        request.setStock(10);

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}