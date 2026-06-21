package com.example.demo.dto;

import com.example.demo.entity.Account.AccountType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class AccountDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "Customer ID is required")
        private Long customerId;

        @NotNull(message = "Account type is required")
        private AccountType accountType; 
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Long id;
        private String accountNumber;
        private AccountType accountType;
        private BigDecimal balance;
        private String status;
        private String createdAt;
        private Long customerId;
        private String customerName;
    }
}