package com.example.loyalty.web.dto;

import jakarta.validation.constraints.NotNull;

public record MerchantStatusRequest(
        @NotNull(message = "isActive is required")
        Boolean isActive
) {}
