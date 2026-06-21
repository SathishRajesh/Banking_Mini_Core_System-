package com.example.demo.service;

import com.example.demo.entity.Customer;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("sathish")
                .email("sathish@gmail.com")
                .phone("9876543210")
                .build();
    }

    @Test
    void shouldCreateCustomerSuccessfully() {
        when(customerRepository.existsByEmail(customer.getEmail()))
            .thenReturn(false);
        when(customerRepository.existsByPhone(customer.getPhone()))
            .thenReturn(false);
        when(customerRepository.save(customer))
            .thenReturn(customer);

        Customer result = customerService.createCustomer(customer);

        assertNotNull(result);
        assertEquals("sathish", result.getName());
        assertEquals("sathish@gmail.com", result.getEmail());
        verify(customerRepository, times(1)).save(customer);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(customerRepository.existsByEmail(customer.getEmail()))
            .thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> customerService.createCustomer(customer));

        assertTrue(ex.getMessage().contains("Email already exists"));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPhoneAlreadyExists() {
        when(customerRepository.existsByEmail(customer.getEmail()))
            .thenReturn(false);
        when(customerRepository.existsByPhone(customer.getPhone()))
            .thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> customerService.createCustomer(customer));

        assertTrue(ex.getMessage().contains("Phone already exists"));
    }

    @Test
    void shouldGetCustomerById() {
        when(customerRepository.findById(1L))
            .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("sathish", result.getName());
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        when(customerRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> customerService.getCustomerById(99L));
    }
}