package com.example.demo.dto;

import com.example.demo.entity.Transaction.TransactionType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class TransactionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "Account ID is required")
        private Long accountId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01",
                message = "Amount must be greater than 0")
        private BigDecimal amount;

        private String description;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransferRequest {

        @NotNull(message = "From Account ID is required")
        private Long fromAccountId;

        @NotNull(message = "To Account ID is required")
        private Long toAccountId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01",
                message = "Amount must be greater than 0")
        private BigDecimal amount;

        private String description;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Long id;
        private TransactionType type;
        private BigDecimal amount;
        private BigDecimal balanceAfter;
        private String description;
        private Long toAccountId;
        private String createdAt;
        private Long accountId;
    }
}