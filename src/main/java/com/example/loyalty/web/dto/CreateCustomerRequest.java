package com.example.loyalty.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CreateCustomerRequest(
        @NotBlank(message = "fullName is required")
        @Size(max = 160, message = "fullName must be at most 160 characters")
        String fullName,

        @Size(max = 32, message = "phone must be at most 32 characters")
        String phone
) {}
