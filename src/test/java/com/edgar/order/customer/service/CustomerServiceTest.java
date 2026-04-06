package com.edgar.order.customer.service;

import com.edgar.order.common.exception.CustomerNotFoundException;
import com.edgar.order.customer.dto.CreateCustomerRequest;
import com.edgar.order.customer.dto.CustomerResponse;
import com.edgar.order.customer.entity.Customer;
import com.edgar.order.customer.mapper.CustomerMapper;
import com.edgar.order.customer.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import org.springframework.data.domain.*;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repository;

    @Mock
    private CustomerMapper mapper;

    @InjectMocks
    private CustomerService service;

    private Customer customer;

    @BeforeEach
    void setup() {
        customer = Customer.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();
    }

    // ✅ CREATE
    @Test
    void shouldCreateCustomer() {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Edgar");
        request.setEmail("edgar@test.com");

        when(repository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = service.create(request);

        assertEquals("Edgar", response.getName());
        verify(repository).save(any(Customer.class));
    }

    // ✅ GET BY ID
    @Test
    void shouldGetCustomerById() {

        when(repository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponse response = service.getById(1L);

        assertEquals("Edgar", response.getName());
    }

    // ❌ NOT FOUND
    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> service.getById(1L));
    }

    // ✅ GET ALL
    @Test
    void shouldGetAllCustomers() {

        Page<Customer> page = new PageImpl<>(List.of(customer));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);

        Page<CustomerResponse> result =
                service.getAll(0, 10, "id", "asc");

        assertEquals(1, result.getTotalElements());
    }

    // ✅ SEARCH BY NAME
    @Test
    void shouldSearchByName() {

        Page<Customer> page = new PageImpl<>(List.of(customer));

        when(repository.findByNameContainingIgnoreCase(eq("Edgar"), any()))
                .thenReturn(page);

        when(mapper.toResponse(any())).thenReturn(
                CustomerResponse.builder().name("Edgar").build()
        );

        Page<CustomerResponse> result =
                service.search("Edgar", null, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    // ✅ SEARCH BY EMAIL
    @Test
    void shouldSearchByEmail() {

        Page<Customer> page = new PageImpl<>(List.of(customer));

        when(repository.findByEmailContainingIgnoreCase(eq("test"), any()))
                .thenReturn(page);

        when(mapper.toResponse(any())).thenReturn(
                CustomerResponse.builder().email("edgar@test.com").build()
        );

        Page<CustomerResponse> result =
                service.search(null, "test", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    // ✅ SEARCH BY NAME AND EMAIL
    @Test
    void shouldSearchByNameAndEmail() {

        Page<Customer> page = new PageImpl<>(List.of(customer));

        when(repository
                .findByNameContainingIgnoreCaseAndEmailContainingIgnoreCase(
                        eq("Edgar"), eq("test"), any()))
                .thenReturn(page);

        when(mapper.toResponse(any())).thenReturn(
                CustomerResponse.builder().name("Edgar").build()
        );

        Page<CustomerResponse> result =
                service.search("Edgar", "test", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }
}