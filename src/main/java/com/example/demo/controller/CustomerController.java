package com.example.demo.controller;

import com.example.demo.dto.CustomerDTO;
import com.example.demo.entity.Customer;
import com.example.demo.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Slf4j

public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerDTO.Response> createCustomer(@Valid @RequestBody CustomerDTO.Request request) {

        log.info("Request to create customer: {}", request.getEmail());

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        Customer saved = customerService.createCustomer(customer);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping
    public ResponseEntity<List<CustomerDTO.Response>> getAllCustomers() {
        log.info("Request to get all customers");

        List<CustomerDTO.Response> response = customerService
                .getAllCustomers()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO.Response> getCustomerById( @PathVariable Long id) {

        log.info("Request to get customer by id: {}", id);
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(toResponse(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO.Response> updateCustomer(@PathVariable Long id,@Valid @RequestBody CustomerDTO.Request request) {

        log.info("Request to update customer: {}", id);

        Customer updated = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();

        Customer saved = customerService.updateCustomer(id, updated);
        return ResponseEntity.ok(toResponse(saved));
    }

    private CustomerDTO.Response toResponse(Customer customer) {
        return CustomerDTO.Response.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .createdAt(customer.getCreatedAt().toString())
                .build();
    }
}