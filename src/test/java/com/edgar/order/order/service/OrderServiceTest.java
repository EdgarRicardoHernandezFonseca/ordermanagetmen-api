package com.edgar.order.order.service;

import com.edgar.order.common.exception.CustomerNotFoundException;
import com.edgar.order.common.exception.InsufficientStockException;
import com.edgar.order.common.exception.ProductNotFoundException;
import com.edgar.order.customer.entity.Customer;
import com.edgar.order.customer.repository.CustomerRepository;
import com.edgar.order.order.dto.CreateOrderRequest;
import com.edgar.order.order.dto.OrderItemRequest;
import com.edgar.order.order.entity.Order;
import com.edgar.order.order.entity.OrderStatus;
import com.edgar.order.order.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private Product product;

    @BeforeEach
    void setup() {
        customer = Customer.builder()
                .id(1L)
                .name("Edgar")
                .email("edgar@test.com")
                .build();

        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(BigDecimal.valueOf(50))
                .stock(10)
                .build();
    }

    // ✅ SUCCESS
    @Test
    void shouldCreateOrderSuccessfully() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1L);

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(2);

        request.setItems(List.of(item));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        var response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(OrderStatus.CREATED, response.getStatus());
        assertEquals(BigDecimal.valueOf(100), response.getTotalAmount());

        verify(orderRepository).save(any(Order.class));
    }

    // ❌ CUSTOMER NOT FOUND
    @Test
    void shouldThrowWhenCustomerNotFound() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> orderService.createOrder(request));
    }

    // ❌ PRODUCT NOT FOUND
    @Test
    void shouldThrowWhenProductNotFound() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1L);

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(1);

        request.setItems(List.of(item));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> orderService.createOrder(request));
    }

    // ❌ INSUFFICIENT STOCK
    @Test
    void shouldThrowWhenStockIsInsufficient() {

        product.setStock(1);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1L);

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(5);

        request.setItems(List.of(item));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class,
                () -> orderService.createOrder(request));
    }

    // ✅ UPDATE STATUS
    @Test
    void shouldUpdateOrderStatusSuccessfully() {

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CREATED)
                .customer(customer)
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        var response = orderService.updateOrderStatus(1L, OrderStatus.PAID);

        assertEquals(OrderStatus.PAID, response.getStatus());
    }

    // ❌ INVALID TRANSITION
    @Test
    void shouldFailInvalidStatusTransition() {

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CREATED)
                .customer(customer)
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(RuntimeException.class,
                () -> orderService.updateOrderStatus(1L, OrderStatus.SHIPPED));
    }
}