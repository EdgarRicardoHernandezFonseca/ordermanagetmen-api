package com.edgar.order.customer.controller;

import com.edgar.order.customer.dto.CreateCustomerRequest;
import com.edgar.order.customer.dto.CustomerResponse;
import com.edgar.order.customer.service.CustomerService;
import com.edgar.order.security.jwt.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService service;
    
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ CREATE
    @Test
    void shouldCreateCustomer() throws Exception {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Edgar");
        request.setEmail("edgar@test.com");

        CustomerResponse response = CustomerResponse.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        when(service.create(any(CreateCustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Edgar"));
    }

    // ✅ GET BY ID
    @Test
    void shouldGetCustomerById() throws Exception {

        CustomerResponse response = CustomerResponse.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        when(service.getById(1L)).thenReturn(response);

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("edgar@test.com"));
    }

    // ✅ GET ALL
    @Test
    void shouldGetAllCustomers() throws Exception {

        CustomerResponse response = CustomerResponse.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        Page<CustomerResponse> page = new PageImpl<>(List.of(response));

        when(service.getAll(0, 10, "id", "asc"))
                .thenReturn(page);

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Edgar"));
    }

    // ✅ SEARCH
    @Test
    void shouldSearchCustomers() throws Exception {

        CustomerResponse response = CustomerResponse.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        Page<CustomerResponse> page = new PageImpl<>(List.of(response));

        when(service.search(eq("Edgar"), eq(null), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/customers/search")
                .param("name", "Edgar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Edgar"));
    }
}