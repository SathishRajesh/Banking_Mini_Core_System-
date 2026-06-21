package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class CustomerDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Invalid email format")
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^[0-9]{10}$",
                message = "Phone must be 10 digits")
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Long id;
        private String name;
        private String email;
        private String phone;
        private String createdAt;
    }
}