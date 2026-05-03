package com.example.loyalty.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RedeemRequest(
        @NotNull(message = "merchantId is required")
        Long merchantId,

        @NotNull(message = "customerId is required")
        Long customerId,

        @NotNull(message = "points is required")
        @Min(value = 1, message = "points must be at least 1")
        Integer points
) {}
