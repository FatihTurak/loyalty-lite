package com.example.loyalty.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record PurchaseRequest(
        @NotNull(message = "merchantId is required")
        Long merchantId,

        @NotNull(message = "customerId is required")
        Long customerId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be positive")
        BigDecimal amount
) {}
