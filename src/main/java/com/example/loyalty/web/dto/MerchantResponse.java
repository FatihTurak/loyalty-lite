package com.example.loyalty.web.dto;

import java.time.Instant;

public record MerchantResponse(
        Long id,
        String name,
        boolean active,
        Instant createdAt
) {}
